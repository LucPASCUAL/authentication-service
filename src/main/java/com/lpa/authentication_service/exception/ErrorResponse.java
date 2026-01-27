package com.lpa.authentication_service.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_EMPTY) //parameter won't be displayed if it's null or empty
public record ErrorResponse(int status, String method, String error, String message, String path, Instant timestamp,
                            List<Map<String, String>> cause) {
    /**
      * This factory initialize:
      * <ul>
      *  <li>status: the HTTP response code</li>
      *  <li>method: the HTTP method</li>
      *  <li>error: the text associated with the HTTP code</li>o
      *  <li>message: the error description</li>
      *  <li>path: the path of the request</li>
      *  <li>timestamp: the current date/time</li>
      *  <li>cause: a list of fields that caused an error. <br />
      *   for example:
      *   <pre>
      *      "cause": [
      *         {"field": "username", "error": "username is mandatory"},
      *         {"field": "password", "error": "must contain at least 8 characters"}
      *      ]
      *   </pre>
      *  </li>
      * </ul>
      *
      * @param status the HTTP response code
      * @param message the text associated with the HTTP code
      * @param path the path of the request
      * @param cause a list of fields that caused an error
      * @return an immutable ErrorResponse
      */
    public static ErrorResponse of(HttpStatus status, String method, String message, String path, List<Map<String, String>> cause) {
        return new ErrorResponse(
                status.value(),
                method,
                status.getReasonPhrase(),
                message,
                path,
                Instant.now(),
                cause
        );
    }
}
