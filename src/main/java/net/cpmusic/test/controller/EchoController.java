package net.cpmusic.test.controller;

import java.util.*;
import java.util.stream.Collectors;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.val;
import net.cpmusic.test.dto.JsonPayload;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EchoController {

    private static final Logger LOG = LoggerFactory.getLogger(EchoController.class);

    @RequestMapping(
            value = "/**",
            produces = MediaType.APPLICATION_JSON_VALUE,
            method = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT,
                    RequestMethod.PATCH, RequestMethod.DELETE, RequestMethod.OPTIONS})
    public ResponseEntity<JsonPayload> echoBack(HttpServletRequest request,
                                                @AuthenticationPrincipal Jwt jwt,
                                                @RequestBody(required = false) byte[] rawBody) {

        val headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        Collections.list(request.getHeaderNames()).forEach(name ->
                headers.put(name, Collections.list(request.getHeaders(name))));

        val cookies = Optional.ofNullable(request.getCookies())
                .stream().flatMap(Arrays::stream)
                .collect(Collectors.toMap(Cookie::getName, Cookie::getValue, (a, b) -> b));

        val response = new JsonPayload();
        response.set(JsonPayload.PROTOCOL, request.getProtocol());
        response.set(JsonPayload.METHOD, request.getMethod());
        response.set(JsonPayload.HEADERS, headers);
        response.set(JsonPayload.COOKIES, cookies);
        response.set(JsonPayload.PARAMETERS, request.getParameterMap());
        response.set(JsonPayload.PATH, request.getRequestURI());
        response.set(JsonPayload.BODY,
                rawBody != null ? Base64.getEncoder().encodeToString(rawBody) : null);
        response.set("claims", jwt != null ? jwt.getClaims() : null); // проверить, что JWT дошёл

        LOG.info("{} {} params={}", request.getMethod(), request.getRequestURI(),
                request.getParameterMap());

        return ResponseEntity.ok(response);
    }
}

