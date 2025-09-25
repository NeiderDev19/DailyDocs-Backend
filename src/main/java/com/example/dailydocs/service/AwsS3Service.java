package com.example.dailydocs.service;

import java.io.InputStream;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public interface AwsS3Service {

    //Cargar los archivos al bucket S3
	String uploadFile(MultipartFile file);
	
	//listar archivos del bucket
	List<String> getObjectFromS3();
	
	//descargar archivos del bucket
	InputStream downloadFile(String key);

    void deleteObjectFromS3(String objectKey);

	String uploadFileCarpeta(MultipartFile file, String folder);

}
