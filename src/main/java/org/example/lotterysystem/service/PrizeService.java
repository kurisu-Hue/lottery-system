package org.example.lotterysystem.service;

import jakarta.validation.Valid;
import org.example.lotterysystem.controller.param.CreatePrizeParam;
import org.example.lotterysystem.controller.param.PageParam;
import org.example.lotterysystem.service.dto.PageListDTO;
import org.example.lotterysystem.service.dto.PrizeDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface PrizeService {
    /**
     * 创建奖品
     *
     * @param param   奖品信息
     * @param picFile 奖品图片，可以为空
     * @return 新建奖品的主键 id
     */
    Long createPrize(@Valid CreatePrizeParam param, MultipartFile picFile);




    /**
     * 翻页查询
     * @param param
     * @return
     */
    PageListDTO<PrizeDTO> findPrizeList(PageParam param);
}
