package com.app.SpringbootApplication.application.exception;

public class InValidTimeEntryException extends Exception{
    public InValidTimeEntryException (String message){
        super(message);
    }
}
