package io.github.stormino.megatron.download;

/** The download was cancelled through {@link DownloadControl#cancel()}. */
public class DownloadCancelledException extends DownloadException {

    private static final long serialVersionUID = 1L;

    public DownloadCancelledException(String message) {
        super(message);
    }
}
