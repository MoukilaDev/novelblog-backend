package com.moukiladev.novelblog.dto;


public class ExceptionDtoResponse {

    private String message;

    public ExceptionDtoResponse(){}
    public ExceptionDtoResponse(String message){
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
}
