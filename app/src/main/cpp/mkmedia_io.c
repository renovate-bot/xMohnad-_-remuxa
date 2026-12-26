#include "mkmedia_internal.h"
#include "mkmedia_log.h"

#include <errno.h>
#include <fcntl.h>
#include <libavutil/bprint.h>
#include <limits.h>
#include <stdarg.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>
#include <unistd.h>

void media_strerror(int err, char *buffer, size_t buffer_size) {
  if (buffer && buffer_size > 0)
    av_strerror(err, buffer, buffer_size);
}

void log_failure(const char *operation, int err) {
  char message[MEDIA_ERROR_MAX];
  media_strerror(err, message, sizeof(message));
  LOG_ERROR("%s failed: %s (%d)", operation, message, err);
}

/* Per-thread capture of FFmpeg log output (used by media_dump) */
typedef struct {
  bool is_active;
  AVBPrint buffer;
} LogCapture;

static _Thread_local LogCapture log_capture;

/* Captures while media_dump runs, otherwise forwards warnings and errors to logcat */
static void ffmpeg_log_callback(void *avcl, int level, const char *fmt, va_list args) {
  level &= 0xff;
  if (log_capture.is_active) {
    if (level <= AV_LOG_INFO)
      av_vbprintf(&log_capture.buffer, fmt, args);
    return;
  }
  if (level > AV_LOG_WARNING)
    return;

  static _Thread_local int print_prefix = 1;
  char line[512];
  av_log_format_line(avcl, level, fmt, args, line, sizeof(line), &print_prefix);

  size_t len = strlen(line);
  if (len > 0 && line[len - 1] == '\n')
    line[len - 1] = '\0';

  if (level <= AV_LOG_ERROR)
    LOG_ERROR("ffmpeg: %s", line);
  else
    LOG_WARN("ffmpeg: %s", line);
}

void media_init(void) {
  av_log_set_callback(ffmpeg_log_callback);
}

int media_dump(const Media *media, char **dump_out) {
  if (!dump_out)
    return AVERROR(EINVAL);
  *dump_out = NULL;
  if (!media)
    return AVERROR(EINVAL);

  log_capture.is_active = true;
  av_bprint_init(&log_capture.buffer, 0, AV_BPRINT_SIZE_UNLIMITED);
  av_dump_format(media->format_ctx, 0, media->format_ctx->url ? media->format_ctx->url : "", 0);
  log_capture.is_active = false;

  if (!av_bprint_is_complete(&log_capture.buffer)) {
    av_bprint_finalize(&log_capture.buffer, NULL);
    return AVERROR(ENOMEM);
  }

  char *text = NULL;
  int err = av_bprint_finalize(&log_capture.buffer, &text);
  if (err < 0)
    return err;
  if (!text)
    return AVERROR(ENOMEM);

  *dump_out = text;
  return 0;
}

void media_free_string(char *text) {
  av_free(text);
}

int fd_write_all(int fd, const uint8_t *buffer, size_t size) {
  while (size > 0) {
    ssize_t written = write(fd, buffer, size);
    if (written < 0)
      return AVERROR(errno);
    buffer += written;
    size -= (size_t)written;
  }
  return 0;
}

/* Opens a duplicated copy of fd through FFmpeg's built-in fd: protocol */
int open_fd_avio(AVIOContext **avio_out, int fd, int flags) {
  *avio_out = NULL;
  if (fd < 0)
    return AVERROR(EINVAL);

  AVDictionary *opts = NULL;
  int status = av_dict_set_int(&opts, "fd", fd, 0);
  if (status < 0)
    return status;

  status = avio_open2(avio_out, "fd:", flags, NULL, &opts);
  av_dict_free(&opts);
  return status;
}

/* Reads a whole regular file into a padded buffer */
int read_fd_bytes(int fd, uint8_t **data_out, size_t *size_out) {
  struct stat st;
  if (fstat(fd, &st) < 0)
    return AVERROR(errno);
  if (!S_ISREG(st.st_mode))
    return AVERROR(S_ISDIR(st.st_mode) ? EISDIR : EINVAL);
  if (st.st_size <= 0)
    return AVERROR_INVALIDDATA;
  if ((uint64_t)st.st_size > (uint64_t)MAX_ATTACHMENT_SIZE ||
      (uint64_t)st.st_size > (uint64_t)(INT_MAX - AV_INPUT_BUFFER_PADDING_SIZE))
    return AVERROR(EFBIG);
  if (lseek(fd, 0, SEEK_SET) < 0)
    return AVERROR(errno);

  size_t file_size = (size_t)st.st_size;
  uint8_t *data = av_mallocz(file_size + AV_INPUT_BUFFER_PADDING_SIZE);
  if (!data)
    return AVERROR(ENOMEM);

  size_t total_read = 0;
  while (total_read < file_size) {
    ssize_t bytes_read = read(fd, data + total_read, file_size - total_read);
    if (bytes_read < 0) {
      int err = AVERROR(errno);
      av_free(data);
      return err;
    }
    if (bytes_read == 0)
      break;
    total_read += (size_t)bytes_read;
  }
  if (total_read == 0) {
    av_free(data);
    return AVERROR_INVALIDDATA;
  }

  *data_out = data;
  *size_out = total_read;
  return 0;
}
