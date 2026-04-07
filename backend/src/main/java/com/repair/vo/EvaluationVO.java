package com.repair.vo;

import com.repair.entity.Evaluation;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评价视图对象
 */
@Data
public class EvaluationVO {

    private Long id;
    private Long orderId;
    private Long residentId;
    private Long technicianId;
    private Integer rating;
    private String content;
    private LocalDateTime createdAt;

    // 关联信息
    private String residentName;
    private String technicianName;
    private String orderNo;

    public static EvaluationVO fromEntity(Evaluation evaluation) {
        if (evaluation == null) {
            return null;
        }
        EvaluationVO vo = new EvaluationVO();
        vo.setId(evaluation.getId());
        vo.setOrderId(evaluation.getOrderId());
        vo.setResidentId(evaluation.getResidentId());
        vo.setTechnicianId(evaluation.getTechnicianId());
        vo.setRating(evaluation.getRating());
        vo.setContent(evaluation.getContent());
        vo.setCreatedAt(evaluation.getCreatedAt());
        return vo;
    }
}
