package edu.hcmute.brewskill.practice.dto;

import java.io.InputStream;

public record MediaUpload(String contentType, long size, InputStream content) {}
