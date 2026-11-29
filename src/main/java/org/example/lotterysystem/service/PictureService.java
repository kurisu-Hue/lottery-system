package org.example.lotterysystem.service;


import org.springframework.web.multipart.MultipartFile;

public interface PictureService {
    /**
     * 保存图片
     * @param pic
     * @return
     */
    String savePicture(MultipartFile pic);


}
