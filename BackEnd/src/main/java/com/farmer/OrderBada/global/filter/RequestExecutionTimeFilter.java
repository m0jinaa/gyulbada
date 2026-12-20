
package com.farmer.OrderBada.global.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

@Slf4j
public class RequestExecutionTimeFilter extends OncePerRequestFilter {

        @Override
        protected void doFilterInternal(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        FilterChain filterChain) throws ServletException, IOException {

                // 요청 시작 시간 기록
                long startTime = System.nanoTime();

                // 응답 임시 보관
                ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

                try {
                        // 요청 처리
                        filterChain.doFilter(request, responseWrapper);
                } finally {
                        // 요청 종료 시간 기록
                        long endTime = System.nanoTime();

                        // 요청 처리 시간 계산
                        long executionTime = (endTime - startTime) / 1_000_000;

                        // 응답 헤더에 처리 시간 추가
                        responseWrapper.setHeader(
                                        "X-Execution-Time-Ms",
                                        String.valueOf(executionTime));

                        log.info(
                                        "API 요청 처리 시간: method={}, uri={}, executionTime={}ms",
                                        request.getMethod(),
                                        request.getRequestURI(),
                                        executionTime);

                        responseWrapper.copyBodyToResponse();
                }
        }
}
