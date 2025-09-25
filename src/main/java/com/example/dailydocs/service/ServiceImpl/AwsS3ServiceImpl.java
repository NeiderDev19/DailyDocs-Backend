package com.example.dailydocs.service.ServiceImpl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.amazonaws.services.s3.model.PutObjectRequest;
import com.amazonaws.AmazonServiceException;
import com.amazonaws.services.s3.AmazonS3;

import com.example.dailydocs.service.AwsS3Service;

@Service
public class AwsS3ServiceImpl implements AwsS3Service {

    private static final org.slf4j.Logger LOGGER = LoggerFactory.getLogger(AwsS3ServiceImpl.class);

    @Autowired
    private AmazonS3 amazonS3;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    @Override
    public String uploadFile(MultipartFile file) {
        File mainFile = new File(file.getOriginalFilename());
        try (FileOutputStream stream = new FileOutputStream(mainFile)) {
            stream.write(file.getBytes());
            String newFileName = System.currentTimeMillis() + "_" + mainFile.getName();
            LOGGER.info("Subiendo archivo con el nombre " + newFileName);
            PutObjectRequest request = new PutObjectRequest(bucketName, newFileName, mainFile);

            amazonS3.putObject(request);

            // Devolver la URL del archivo subido
            return amazonS3.getUrl(bucketName, newFileName).toString();

        } catch (IOException e) {
            LOGGER.error(e.getMessage(), e);
            throw new RuntimeException("Error al subir el archivo a s3", e);
        }
    }

    @Override
    public List<String> getObjectFromS3() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getObjectFromS3'");
    }

    @Override
    public InputStream downloadFile(String key) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'downloadFile'");
    }

    @Override
    public void deleteObjectFromS3(String objectKey) {
        try {
            amazonS3.deleteObject(bucketName, objectKey);
            System.out.println("Archivo eliminado de S3: " + objectKey);
        } catch (AmazonServiceException e) {
            throw new RuntimeException("Error al eliminar archivo de S3: " + e.getMessage(), e);
        }
    }

    @Override
    public String uploadFileCarpeta(MultipartFile file, String folder) {
        File mainFile = new File(file.getOriginalFilename());
        try (FileOutputStream stream = new FileOutputStream(mainFile)) {
            stream.write(file.getBytes());

            // Asegurarse de que la carpeta termina con "/"
            if (!folder.endsWith("/")) {
                folder += "/";
            }

            // Concatenar la carpeta al nombre del archivo
            String newFileName = folder + System.currentTimeMillis() + "_" + mainFile.getName();
            LOGGER.info("Subiendo archivo a la carpeta '" + folder + "' con el nombre " + newFileName);

            // Crear una solicitud para subir el archivo a S3
            PutObjectRequest request = new PutObjectRequest(bucketName, newFileName, mainFile);
            amazonS3.putObject(request);

            // Devolver la URL del archivo subido
            return amazonS3.getUrl(bucketName, newFileName).toString();
        } catch (IOException e) {
            LOGGER.error(e.getMessage(), e);
            throw new RuntimeException("Error al subir el archivo a S3", e);
        }
    }

}
