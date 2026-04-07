package com.repair.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.repair.aspect.OperationLogAnnotation;
import com.repair.exception.BusinessException;
import com.repair.dto.AnnouncementDTO;
import com.repair.entity.Announcement;
import com.repair.entity.User;
import com.repair.mapper.AnnouncementMapper;
import com.repair.mapper.UserMapper;
import com.repair.security.SecurityUtils;
import com.repair.service.AnnouncementService;
import com.repair.vo.AnnouncementVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 公告服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnnouncementServiceImpl implements AnnouncementService {

    private final AnnouncementMapper announcementMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    @OperationLogAnnotation(module = "公告管理", action = "发布公告")
    public AnnouncementVO create(AnnouncementDTO dto) {
        Long userId = SecurityUtils.getCurrentUserId();

        Announcement announcement = new Announcement();
        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcement.setPublisherId(userId);

        announcementMapper.insert(announcement);

        log.info("公告发布成功: id={}, title={}", announcement.getId(), announcement.getTitle());

        return buildAnnouncementVO(announcement);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "公告管理", action = "更新公告")
    public AnnouncementVO update(Long id, AnnouncementDTO dto) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new BusinessException(BusinessException.PARAM_ERROR, "公告不存在");
        }

        announcement.setTitle(dto.getTitle());
        announcement.setContent(dto.getContent());
        announcementMapper.updateById(announcement);

        log.info("公告更新成功: id={}, title={}", id, dto.getTitle());

        return buildAnnouncementVO(announcement);
    }

    @Override
    public IPage<AnnouncementVO> getAnnouncements(int page, int size) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<Announcement>()
                .orderByDesc(Announcement::getCreatedAt);

        IPage<Announcement> announcementPage = announcementMapper.selectPage(new Page<>(page, size), wrapper);

        return announcementPage.convert(this::buildAnnouncementVO);
    }

    @Override
    @Transactional
    @OperationLogAnnotation(module = "公告管理", action = "删除公告")
    public void delete(Long id) {
        announcementMapper.deleteById(id);
        log.info("公告删除成功: id={}", id);
    }

    private AnnouncementVO buildAnnouncementVO(Announcement announcement) {
        AnnouncementVO vo = AnnouncementVO.fromEntity(announcement);

        User publisher = userMapper.selectById(announcement.getPublisherId());
        if (publisher != null) {
            vo.setPublisherName(publisher.getRealName());
        }

        return vo;
    }
}
