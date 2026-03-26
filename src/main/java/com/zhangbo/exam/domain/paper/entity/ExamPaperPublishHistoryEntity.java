package com.zhangbo.exam.domain.paper.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("exam_paper_publish_history")
public class ExamPaperPublishHistoryEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long paperId;
    private Integer versionNo;
    private String publishStatus;
    private String randomSeed;
    private LocalDateTime publishTime;
    private String summarySnapshot;
    private String resultSnapshot;
}
