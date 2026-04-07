package com.repair.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.AnnouncementDTO;
import com.repair.vo.AnnouncementVO;

/**
 * 公告服务接口
 */
public interface AnnouncementService {

    /**
     * 发布公告
     */
    AnnouncementVO create(AnnouncementDTO dto);

    /**
     * 更新公告
     */
    AnnouncementVO update(Long id, AnnouncementDTO dto);

    /**
     * 获取公告列表
     */
    IPage<AnnouncementVO> getAnnouncements(int page, int size);

    /**
     * 删除公告
     */
    void delete(Long id);
}
