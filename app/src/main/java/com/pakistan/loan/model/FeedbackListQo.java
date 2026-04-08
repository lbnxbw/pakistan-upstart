package com.pakistan.loan.model;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackListQo {
    private String message;
    private String image;
    private String replyContent;
}
//{id=2041485009755308033, userId=2033919532023705601, appId=1000001.0, message=1345667778, image=, createTime=2026-04-07 16:55:30, replyContent=123123123, replyTime=2026-04-07 19:55:39, isRead=0.0, whatsApp=123123},