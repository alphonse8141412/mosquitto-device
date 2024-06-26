package com.faal.exceptions;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.web.client.HttpStatusCodeException;

import java.nio.charset.Charset;

public class BadRequestHttpException extends HttpStatusCodeException {
    private static final long serialVersionUID = 1L;

    public BadRequestHttpException() {
        super(HttpStatus.BAD_REQUEST);
    }

    public BadRequestHttpException(String statusText) {
        super(HttpStatus.BAD_REQUEST, statusText);
    }

    public BadRequestHttpException(String statusText,
                                   @Nullable byte[] responseBody, @Nullable Charset responseCharset) {
        super(HttpStatus.BAD_REQUEST, statusText, responseBody, responseCharset);
    }

    public BadRequestHttpException(HttpStatus statusCode, String statusText,
                                   @Nullable HttpHeaders responseHeaders, @Nullable byte[] responseBody,
                                   @Nullable Charset responseCharset) {
        super(statusCode, statusText, responseHeaders, responseBody, responseCharset);
    }

}
