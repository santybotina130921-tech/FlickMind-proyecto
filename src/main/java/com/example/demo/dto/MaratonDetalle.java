package com.example.demo.dto;

import java.util.List;

import com.example.demo.model.Maraton;

public record MaratonDetalle(Maraton maraton, List<ItemDetalle> items) {
}
