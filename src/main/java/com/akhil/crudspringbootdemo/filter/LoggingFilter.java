package com.akhil.crudspringbootdemo.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * @author akhil
 **/

@Component
public class LoggingFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {

        HttpServletRequest httpServletRequest = (HttpServletRequest) request;
        HttpServletResponse httpServletResponse = (HttpServletResponse) response;

        UUID requestId = UUID.randomUUID();
        Long currentTime = System.currentTimeMillis();

        httpServletResponse.setHeader("X-Request-ID", String.valueOf(requestId));
        System.out.println(LocalDateTime.now() + " User has hit " + httpServletRequest.getMethod() + " method " + httpServletRequest.getRequestURI() + " with request id " + requestId + ".");

        try {
            chain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - currentTime;
            System.out.println(LocalDateTime.now() + " User has exited " + httpServletRequest.getMethod()
                    + " method " + httpServletRequest.getRequestURI() + " with request id " + requestId
                    + " with status " + httpServletResponse.getStatus()
                    + " in " + duration + " milli seconds.");
        }
    }
}
