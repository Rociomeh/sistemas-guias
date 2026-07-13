package com.empresa.guias.service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@Service
public class S3Service {

    @Autowired
    private AmazonS3 amazonS3;

    @Value("${cloud.aws.s3.bucket}")
    private String bucketName;

    public String subirArchivo(MultipartFile archivo) {
        try {
            String nombreArchivo = UUID.randomUUID().toString() + "-" + archivo.getOriginalFilename();
            
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(archivo.getSize());
            metadata.setContentType(archivo.getContentType());

            amazonS3.putObject(new PutObjectRequest(bucketName, nombreArchivo, archivo.getInputStream(), metadata));

            return amazonS3.getUrl(bucketName, nombreArchivo).toString();

        } catch (IOException e) {
            throw new RuntimeException("Error al subir el archivo a AWS S3", e);
        }
    }
}