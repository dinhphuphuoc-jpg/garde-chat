package edu.utah.uauthorbot.model;


import java.util.LinkedList;
import java.util.List;

public class ApiRequestInput {
    private String url;
    private String method; // e.g., GET, POST, PUT
    private List<ParamEntry> headers; // Optional headers
    private List<ParamEntry> queryParams; // Query parameters
    private String body; // For POST/PUT requests (optional)

    public ApiRequestInput() {
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public List<ParamEntry> getHeaders() {
        if (this.headers == null) {
            this.headers = new LinkedList<>();
        }
        return headers;
    }

    public void setHeaders(List<ParamEntry> headers) {
        this.headers = headers;
    }

    public List<ParamEntry> getQueryParams() {
        if (this.queryParams == null) {
            this.queryParams = new LinkedList<>();
        }
        return queryParams;
    }

    public void setQueryParams(List<ParamEntry> queryParams) {
        this.queryParams = queryParams;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}