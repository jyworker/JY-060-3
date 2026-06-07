package com.myweb.backend.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Record {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String username;
    private String friendUsername;
    private String difficulty;
    private String gameMode;
    private String loser;
    private Integer changeRating;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date gameTime;

    @TableField(exist = false)
    private String teamAUserIds;
    @TableField(exist = false)
    private String teamAUsernames;
    @TableField(exist = false)
    private String teamBUserIds;
    @TableField(exist = false)
    private String teamBUsernames;
    @TableField(exist = false)
    private Integer loserTeamId;
    @TableField(exist = false)
    private String allUserRatings;
    @TableField(exist = false)
    private String allRatingChanges;

    public Record(Integer id, String username, String friendUsername, String difficulty, String gameMode, String loser, Integer changeRating, Date gameTime) {
        this.id = id;
        this.username = username;
        this.friendUsername = friendUsername;
        this.difficulty = difficulty;
        this.gameMode = gameMode;
        this.loser = loser;
        this.changeRating = changeRating;
        this.gameTime = gameTime;
    }
}
