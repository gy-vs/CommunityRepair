package com.repair.vo;

import lombok.Data;

/**
 * 评价统计视图对象
 */
@Data
public class EvaluationStatisticsVO {

    private Long technicianId;
    private String technicianName;
    private Long totalCount;
    private Double averageRating;
    private Long rating5Count;
    private Long rating4Count;
    private Long rating3Count;
    private Long rating2Count;
    private Long rating1Count;
}
