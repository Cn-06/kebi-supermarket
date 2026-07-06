package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("student_score")
public class StudentScore {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String studentName;
    private String subject;
    private Double score;
    private LocalDateTime createTime;
}