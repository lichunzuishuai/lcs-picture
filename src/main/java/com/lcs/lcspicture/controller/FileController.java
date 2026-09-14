package com.lcs.lcspicture.controller;

import cn.hutool.core.io.IoUtil;
import com.lcs.lcspicture.annotation.AutoCheck;
import com.lcs.lcspicture.common.BaseResponse;
import com.lcs.lcspicture.common.ResultUtils;
import com.lcs.lcspicture.constant.UserConstant;
import com.lcs.lcspicture.exception.BusinessException;
import com.lcs.lcspicture.exception.ErrorCode;
import com.lcs.lcspicture.manager.CosManager;
import com.qcloud.cos.model.COSObject;
import com.qcloud.cos.model.COSObjectInputStream;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.File;

@Slf4j
@RestController
@RequestMapping("/file")
public class FileController {
    @Resource
    private CosManager cosManager;

    /**
     * 文件上传
     *
     * @param multipartFile
     * @return
     */
    @PostMapping("/test/upload")
    @AutoCheck(mustRole = UserConstant.ADMIN_ROLE)
    public BaseResponse<String> upload(@RequestPart("file") MultipartFile multipartFile) {
        String fileName = multipartFile.getOriginalFilename();
        String filePath = String.format("test/%s", fileName);
        File file = null;
        try {
            //上传文件
            //在本地创建临时文件
            file = File.createTempFile(filePath, null);
            //将上传的文件保存到临时文件中
            multipartFile.transferTo(file);
            //上传到对象存储
            cosManager.putObject(filePath, file);
            //返回可访问的地址
            return ResultUtils.success(filePath);
        } catch (Exception e) {
            log.error("file upload error,filePath={}", filePath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
        } finally {
            if (file != null) {
                boolean delete = file.delete();
                if (!delete) {
                    log.error("file delete error,filePath={}", filePath);
                }
            }
        }
    }

    /**
     * 文件下载
     */
    @GetMapping("/test/download")
    @AutoCheck(mustRole = UserConstant.ADMIN_ROLE)
    public void download(String filePath, HttpServletResponse response) {
        COSObjectInputStream objectContent = null;
        try {
            COSObject object = cosManager.getObject(filePath);
            objectContent = object.getObjectContent();
            //设置响应头
            response.setContentType("application/octet-stream;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment;filename=" + filePath);
            //byte[] byteArray = IOUtils.toByteArray(objectContent); 腾讯官网提供的sdk
            //写入响应
            response.getOutputStream().write(IoUtil.readBytes(objectContent));
            response.getOutputStream().flush();
        } catch (Exception e) {
            log.error("file download error,filePath={}", filePath, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "下载失败");
        } finally {
            if (objectContent != null) {
                try {
                    objectContent.close();
                } catch (Exception e) {
                    log.error("file close error,filePath={}", filePath, e);
                    throw new BusinessException(ErrorCode.SYSTEM_ERROR, "流关闭失败");
                }
            }
        }
    }
}
