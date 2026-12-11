package com.example.androidchallenge.data;

public interface GreeterRepository {

    String sayHello(String name) throws GreeterException;

    void close();
}
