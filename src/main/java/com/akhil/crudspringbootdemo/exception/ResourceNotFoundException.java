package com.akhil.crudspringbootdemo.exception;

/**
 * @author akhil
 **/
public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(String message){
        super(message);
    }
}
