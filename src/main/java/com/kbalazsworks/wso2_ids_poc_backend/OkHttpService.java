package com.kbalazsworks.wso2_ids_poc_backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kbalazsworks.simple_oidc.exceptions.OidcApiException;
import com.kbalazsworks.simple_oidc.exceptions.OidcException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.HttpUrl;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OkHttpService
{
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final OkHttpClient okHttpClient;

    public <T> T get(String url, Class<T> mapperClass) throws OidcException, OidcApiException
    {
        return get(url, new HashMap<>(), new HashMap<>(), mapperClass);
    }

    // @todo: test
    public <T> T get(String url, Map<String, String> queryParams, Map<String, String> headers, Class<T> mapperClass)
    throws OidcException, OidcApiException
    {

        HttpUrl.Builder urlBuilder = getBuilder(url);

        if (!queryParams.isEmpty())
        {
            for (Map.Entry<String, String> entry : queryParams.entrySet())
            {
                urlBuilder.addQueryParameter(entry.getKey(), entry.getValue());
            }
        }

        String builtUrl = urlBuilder.build().toString();
        Request.Builder requestBuilder = new Request.Builder().url(builtUrl).get();

        if (!headers.isEmpty())
        {
            for (Map.Entry<String, String> entry : headers.entrySet())
            {
                requestBuilder.addHeader(entry.getKey(), entry.getValue());
            }
        }

        try (Response response = okHttpClient.newCall(requestBuilder.build()).execute())
        {
            if (response.body() == null)
            {
                throw new OidcApiException("GET response body is null");
            }

            String body = response.body().string();

            log.info("GET Response: {}", response);

            if (mapperClass == String.class)
            {
                return (T) body;
            }

            return objectMapper.readValue(body, mapperClass);
        } catch (Exception e)
        {
            log.error("GET Response error: {}", e.getMessage(), e);
            throw new OidcApiException("GET Response error", e);
        }
    }

    private HttpUrl.Builder getBuilder(String url) throws OidcException
    {
        try {
            return Optional.ofNullable(HttpUrl.parse(url))
                .map(HttpUrl::newBuilder)
                .orElseThrow(() -> new OidcException("Invalid URL: " + url));
        } catch (Exception e) {
            log.error("HTTP client creation error: {}", e.getMessage(), e);
            throw new OidcException("HTTP client creation error: " + e.getMessage(), e);
        }
    }
}
