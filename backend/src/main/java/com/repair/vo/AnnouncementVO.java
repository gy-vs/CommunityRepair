package com.repair.vo;

import com.repair.entity.Announcement;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 公告视图对象
 */
@Data
public class AnnouncementVO {

    private Long id;
    private String title;
    private String content;
    private Long publisherId;
    private String publisherName;
    private LocalDateTime createdAt;

    public static AnnouncementVO fromEntity(Announcement announcement) {
        if (announcement == null) {
            return null;
        }
        AnnouncementVO vo = new AnnouncementVO();
        vo.setId(announcement.getId());
        vo.setTitle(announcement.getTitle());
        vo.setContent(announcement.getContent());
        vo.setPublisherId(announcement.getPublisherId());
        vo.setCreatedAt(announcement.getCreatedAt());
        return vo;
    }
}
