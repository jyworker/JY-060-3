package com.myweb.backend.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@TableName("team_record")
public class TeamRecord {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private String gameMode;

    private String difficulty;

    private String teamAUserIds;

    private String teamAUsernames;

    private String teamAAvgRating;

    private String teamBUserIds;

    private String teamBUsernames;

    private String teamBAvgRating;

    private Integer loserTeamId;

    private String allUserRatings;

    private String allRatingChanges;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date gameTime;
}
