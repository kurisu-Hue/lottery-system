package org.example.lotterysystem.controller;

import jakarta.validation.Valid;
import org.example.lotterysystem.common.Util.JacksonUtil;
import org.example.lotterysystem.common.annotation.RequireAdmin;
import org.example.lotterysystem.common.errorcode.ControllerErrorCodeConstants;
import org.example.lotterysystem.common.exceotion.ControllerException;
import org.example.lotterysystem.common.pojo.CommonResult;
import org.example.lotterysystem.controller.param.CreatePrizeParam;
import org.example.lotterysystem.controller.param.PageParam;
import org.example.lotterysystem.controller.result.FindPrizeListResult;
import org.example.lotterysystem.service.PictureService;
import org.example.lotterysystem.service.PrizeService;
import org.example.lotterysystem.service.dto.PageListDTO;
import org.example.lotterysystem.service.dto.PrizeDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.stream.Collectors;

@RestController
public class prizeController {
    @Autowired
    private PrizeService prizeService;
    private static final Logger logger = LoggerFactory.getLogger(prizeController.class);
    @Autowired
    private PictureService pictureService;


    @RequireAdmin("仅管理员可以上传奖品图片")
    @RequestMapping("/pic/upload")
    public String uploadPic(MultipartFile file){
        return pictureService.savePicture(file);
    }

    /**
     * 创建奖品
     * <p>
     * 用 multipart/form-data 传两个 part：
     * param   -> JSON 字符串（奖品名、描述、价格），用 @RequestPart 配合 Jackson 转成对象
     * prizePic-> 图片文件，选填
     *
     * @param param
     * @param picFile
     * @return 新建奖品的 id
     */
    @RequireAdmin("仅管理员可以创建奖品")
    @RequestMapping("/prize/create")
    public CommonResult<Long> createPrize(@Valid @RequestPart("param") CreatePrizeParam param,
                                          @RequestPart(value = "prizePic", required = false) MultipartFile picFile){
        logger.info("createPrize CreatePrizeParam:{}", JacksonUtil.writeValueAsString(param));
        return CommonResult.success(prizeService.createPrize(param,picFile));

    }

    /**
     *
     * @param param
     * @return
     */
    @RequestMapping("/prize/find-list")
    public CommonResult<FindPrizeListResult> findPrizeList(PageParam param) {
        logger.info("findPrizeList FindPrizeListParam:{}", JacksonUtil.writeValueAsString(param));
        PageListDTO<PrizeDTO> pageListDTO= prizeService.findPrizeList(param);
        return CommonResult.success(convertToFindPrizeListResult(pageListDTO));

    }

    private FindPrizeListResult convertToFindPrizeListResult(PageListDTO<PrizeDTO> pageListDTO) {
        if(pageListDTO == null){
            throw new ControllerException(ControllerErrorCodeConstants.FIND_PRIZE_LIST_ERROR);
        }
        FindPrizeListResult findPrizeListResult = new FindPrizeListResult();
        findPrizeListResult.setTotal(pageListDTO.getTotal());
        findPrizeListResult.setRecords(
                pageListDTO.getRecords().stream()
                        .map(prizeDTO -> {
                            FindPrizeListResult.PrizeInfo prizeInfo = new FindPrizeListResult.PrizeInfo();
                            prizeInfo.setPrizeId(prizeDTO.getPrizeId());
                            prizeInfo.setPrizeName(prizeDTO.getName());
                            prizeInfo.setDescription(prizeDTO.getDescription());
                            prizeInfo.setPrice(prizeDTO.getPrice());
                            prizeInfo.setImageUrl(prizeDTO.getImageUrl());
                            return prizeInfo;
                        }).collect(Collectors.toList())
        );
        return findPrizeListResult;
    }


}
