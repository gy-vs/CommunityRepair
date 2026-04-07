package com.repair.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.repair.dto.AnnouncementDTO;
import com.repair.service.AnnouncementService;
import com.repair.vo.AnnouncementVO;
import com.repair.vo.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 公告控制器
 */
@RestController
@RequestMapping("/api/announcements")
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementService announcementService;

    /**
     * 发布公告（管理员）
     */
    @PostMapping
    public Result<AnnouncementVO> create(@Valid @RequestBody AnnouncementDTO dto) {
        return Result.success(announcementService.create(dto));
    }

    /**
     * 获取公告列表
     */
    @GetMapping
    public Result<IPage<AnnouncementVO>> getAnnouncements(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(announcementService.getAnnouncements(page, size));
    }

    /**
     * 更新公告（管理员）
     */
    @PutMapping("/{id}")
    public Result<AnnouncementVO> update(@PathVariable Long id, @Valid @RequestBody AnnouncementDTO dto) {
        return Result.success(announcementService.update(id, dto));
    }

    /**
     * 删除公告（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        announcementService.delete(id);
        return Result.success();
    }
}
