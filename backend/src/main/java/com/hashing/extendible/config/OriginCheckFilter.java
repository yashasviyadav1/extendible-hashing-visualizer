package com.hashing.extendible.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * this is a SERVER LEVEL CHECK which extracts the headers 'origin' and 'referer' from the request and then checks
 * them againsts our saved list of safe origins fetched from the server machine's env
 * Origin, Referer both headers are set by the browser itself
 * Origin: usually is the main url / domain of the website that is trying to access the server eg. example.com
 * Referer: usually the url from which user currently is and is trying to access the server eg. example.com/home/1?key=58
 */
@Component
public class OriginCheckFilter extends OncePerRequestFilter {

    private final Set<String> allowedOrigins;

    public OriginCheckFilter(@Value("${app.allowed-origins}") String[] origins) {
        this.allowedOrigins = Arrays.stream(origins)
                .map(String::trim)
                .collect(Collectors.toSet()); // to avoid duplicate from the list
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest req) {
        boolean shouldFilterThisReq = false;
        // we filter only the requests that access the endpoints that start with /api/*, other requests directly goes
        // to controller without filtering (eg. /ping doesn't need to be filtered, anyone should be able to hit that)
        if (req.getRequestURI().startsWith("/api/")) {
            shouldFilterThisReq = Boolean.TRUE;
        }
        return !shouldFilterThisReq; // because func asks TRUE if we don't want to filter thats why we negate
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain)
            throws ServletException, IOException {
        String origin = req.getHeader("Origin"); // usually the url from which req came, (header set my browser)
        String referer = req.getHeader("Referer"); // usually the page url on which user was when he made the req (header set by broser)
        boolean isOriginOk = (origin != null && allowedOrigins.contains(origin));
        boolean isRefererOk = (referer != null && allowedOrigins.stream().anyMatch( // referer should have at least 1 of the allowedOrigins as the prefix
                eachAllowedOrigin -> referer.startsWith(eachAllowedOrigin + "/")
        ));

        if (isOriginOk || isRefererOk) { // we need at least 1 of the origins or referer to be in the allowedlist, because sometimes privacy browser's like brave may remove the referer=None
            chain.doFilter(req, res); // Checking is done, pass the request to the next step maybe controller or whatever.
        } else {
            res.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
        }
    }
}