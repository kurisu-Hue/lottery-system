package org.example.lotterysystem.service.Impl;

import lombok.extern.slf4j.Slf4j;
import org.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import org.example.lotterysystem.common.exceotion.ServiceException;
import org.example.lotterysystem.controller.param.CreatePrizeParam;
import org.example.lotterysystem.controller.param.PageParam;
import org.example.lotterysystem.dao.dataobject.PrizeDO;
import org.example.lotterysystem.dao.mapper.PrizeMapper;
import org.example.lotterysystem.service.PictureService;
import org.example.lotterysystem.service.PrizeService;
import org.example.lotterysystem.service.dto.PageListDTO;
import org.example.lotterysystem.service.dto.PrizeDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class PrizeServiceImpl implements PrizeService {

    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    @Autowired
    private PictureService pictureService;
    @Autowired
    private PrizeMapper  prizeMapper;

    @Override
    public Long createPrize(CreatePrizeParam param, MultipartFile picFile) {
        if (param == null || !StringUtils.hasText(param.getPrizeName())) {
            throw new ServiceException(ServiceErrorCodeConstants.PRIZE_NAME_EMPTY);
        }

        //上传图片：图片是选填的，没选就留 null，列表页会兜底默认图
        String fileName = null;
        if (picFile != null && !picFile.isEmpty()) {
            fileName = pictureService.savePicture(picFile);
        }

        //存表
        PrizeDO prizeDO = new PrizeDO();
        prizeDO.setName(param.getPrizeName().trim());
        prizeDO.setDescription(param.getDescription());
        prizeDO.setPrice(param.getPrice());
        //图片文件名必须落库，否则 prize.image_url 永远是 null
        prizeDO.setImageUrl(fileName);

        //insert 返回的是影响行数，自增主键会被回填到 prizeDO.getId()
        int rows = prizeMapper.insert(prizeDO);
        if (rows <= 0 || prizeDO.getId() == null) {
            log.error("createPrize 插入失败, rows={}, prizeDO={}", rows, prizeDO);
            throw new ServiceException(ServiceErrorCodeConstants.CREATE_PRIZE_ERROR);
        }
        return prizeDO.getId();
    }



    @Override
    public PageListDTO<PrizeDTO> findPrizeList(PageParam param) {
        //总量
        int total=prizeMapper.count();

        //查询当前列表
        //

        List<PrizeDTO> prizeDTOList=new ArrayList<>();
        //要传偏移量还有
        List<PrizeDO> prizeDOList=prizeMapper.selectPrizeList(param.offset(),param.getPageSize());
        for(PrizeDO prizeDO:prizeDOList){
            PrizeDTO prizeDTO=new PrizeDTO();
            prizeDTO.setPrizeId(prizeDO.getId());
            prizeDTO.setName(prizeDO.getName());
            prizeDTO.setDescription(prizeDO.getDescription());
            prizeDTO.setImageUrl(prizeDO.getImageUrl());
            prizeDTO.setPrice(prizeDO.getPrice());
            prizeDTOList.add(prizeDTO);
        }
        return new PageListDTO<>(total,prizeDTOList);

    }
}
