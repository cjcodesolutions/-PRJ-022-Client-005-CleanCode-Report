package main.handlers;

import main.reports.ReportRequest;

public interface ReportHandler {
    void setNextHandler(ReportHandler nextHandler);
    void handleRequest(ReportRequest request);
}
