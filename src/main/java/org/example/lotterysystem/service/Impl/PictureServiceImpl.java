package org.example.lotterysystem.service.Impl;


import org.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import org.example.lotterysystem.common.exceotion.ServiceException;
import org.example.lotterysystem.service.PictureService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

@Component
public class PictureServiceImpl implements PictureService {

    private static final Logger logger = LoggerFactory.getLogger(PictureServiceImpl.class);

    @Value("${pic.local-path}")
    private String picLocalPath;
    @Override
    public String savePicture(MultipartFile pic) {
        if (pic == null || pic.isEmpty()) {
            throw new ServiceException(ServiceErrorCodeConstants.UPLOAD_PIC_ERROR);
        }
        if (picLocalPath == null || picLocalPath.isBlank()) {
            logger.error("savePicture 未配置 pic.local-path");
            throw new ServiceException(ServiceErrorCodeConstants.UPLOAD_PIC_ERROR);
        }

        //创建目录，mkdirs 失败必须拦下来，否则后面 transferTo 会抛一个看不懂的 IOException
        File dir = new File(picLocalPath);
        if (!dir.exists() && !dir.mkdirs() && !dir.exists()) {
            logger.error("savePicture 创建图片目录失败, path={}", dir.getAbsolutePath());
            throw new ServiceException(ServiceErrorCodeConstants.UPLOAD_PIC_ERROR);
        }

        //创建索引，扩展名转小写，避免 .JPG / .PNG 这种大小写混用
        String suffixName = getSuffix(pic.getOriginalFilename());
        String fileName = UUID.randomUUID() + suffixName;

        //图片保存
        try {
            pic.transferTo(new File(dir, fileName));
        } catch (IOException e) {
            logger.error("savePicture 保存图片失败, path={}", new File(dir, fileName).getAbsolutePath(), e);
            throw new ServiceException(ServiceErrorCodeConstants.UPLOAD_PIC_ERROR);
        }
        return fileName;
    }

    /**
     * 取文件后缀，没有后缀就返回空串（不要抛 StringIndexOutOfBoundsException）
     */
    private String getSuffix(String originalFilename) {
        if (originalFilename == null) {
            return "";
        }
        int index = originalFilename.lastIndexOf(".");
        if (index < 0 || index == originalFilename.length() - 1) {
            return "";
        }
        return originalFilename.substring(index).toLowerCase(Locale.ROOT);
    }
}
