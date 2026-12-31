package com.example.rapicon.MaterialSupply.DTO;

import org.jetbrains.annotations.NotNull;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

public record ByteArrayMultipartFile(byte[] data, String filename, String contentType) implements MultipartFile {
    @NotNull
    @Override public String getName() { return "image"; }
    @Override public String getOriginalFilename() { return filename; }
    @Override public String getContentType() { return contentType; }
    @Override public boolean isEmpty() { return data.length == 0; }
    @Override public long getSize() { return data.length; }
    @NotNull
    @Override public byte[] getBytes() { return data; }
    @NotNull
    @Override public InputStream getInputStream() { return new ByteArrayInputStream(data); }
    @Override public void transferTo(File dest) throws IOException { Files.write(dest.toPath(), data); }
}
