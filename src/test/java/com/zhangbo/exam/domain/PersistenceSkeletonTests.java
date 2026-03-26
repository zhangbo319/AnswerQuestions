package com.zhangbo.exam.domain;

import com.zhangbo.exam.domain.answer.entity.AnswerAccessLogEntity;
import com.zhangbo.exam.domain.answer.entity.AnswerItemEntity;
import com.zhangbo.exam.domain.answer.entity.AnswerSheetEntity;
import com.zhangbo.exam.domain.answer.mapper.AnswerAccessLogMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerItemMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerSheetMapper;
import com.zhangbo.exam.domain.category.entity.DictCategoryEntity;
import com.zhangbo.exam.domain.category.mapper.DictCategoryMapper;
import com.zhangbo.exam.domain.paper.entity.ExamPaperEntity;
import com.zhangbo.exam.domain.paper.entity.ExamPaperQuestionEntity;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.session.entity.ExamSessionEntity;
import com.zhangbo.exam.domain.session.entity.ExamSessionReceiverEntity;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import com.zhangbo.exam.domain.user.entity.FeishuUserEntity;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersistenceSkeletonTests {

    @Test
    void feishuUserEntityShouldStoreBasicFields() {
        FeishuUserEntity entity = new FeishuUserEntity();
        entity.setOpenId("ou_xxx");
        entity.setTenantKey("tenant_xxx");
        entity.setName("张三");

        assertEquals("ou_xxx", entity.getOpenId());
        assertEquals("tenant_xxx", entity.getTenantKey());
        assertEquals("张三", entity.getName());
    }

    @Test
    void dictCategoryEntityShouldStoreBasicFields() {
        DictCategoryEntity entity = new DictCategoryEntity();
        entity.setCode("security");
        entity.setName("安全合规");
        entity.setSortNo(1);

        assertEquals("security", entity.getCode());
        assertEquals("安全合规", entity.getName());
        assertEquals(1, entity.getSortNo());
    }

    @Test
    void sessionAndPaperEntitiesShouldStoreBasicFields() {
        ExamPaperEntity paper = new ExamPaperEntity();
        paper.setPaperName("企业竞赛试卷A");
        paper.setPaperMode("exam");
        ExamPaperQuestionEntity question = new ExamPaperQuestionEntity();
        question.setStemSnapshot("题目一");
        question.setScoreSnapshot(5);

        ExamSessionEntity session = new ExamSessionEntity();
        session.setSessionCode("S001");
        session.setStatus("published");

        ExamSessionReceiverEntity receiver = new ExamSessionReceiverEntity();
        receiver.setReceiveStatus("sent");
        receiver.setAnswerStatus("not_started");

        assertEquals("企业竞赛试卷A", paper.getPaperName());
        assertEquals("exam", paper.getPaperMode());
        assertEquals("题目一", question.getStemSnapshot());
        assertEquals(5, question.getScoreSnapshot());
        assertEquals("S001", session.getSessionCode());
        assertEquals("published", session.getStatus());
        assertEquals("sent", receiver.getReceiveStatus());
        assertEquals("not_started", receiver.getAnswerStatus());
    }

    @Test
    void answerEntitiesShouldStoreBasicFields() {
        AnswerSheetEntity sheet = new AnswerSheetEntity();
        sheet.setSheetStatus("answering");
        sheet.setFinalScore(68);

        AnswerItemEntity item = new AnswerItemEntity();
        item.setQuestionType("single");
        item.setUserAnswer("[\"A\"]");

        AnswerAccessLogEntity log = new AnswerAccessLogEntity();
        log.setEventType("submit");

        assertEquals("answering", sheet.getSheetStatus());
        assertEquals(68, sheet.getFinalScore());
        assertEquals("single", item.getQuestionType());
        assertEquals("[\"A\"]", item.getUserAnswer());
        assertEquals("submit", log.getEventType());
    }

    @Test
    void mapperShouldBeInterfaces() {
        assertTrue(FeishuUserMapper.class.isInterface());
        assertTrue(DictCategoryMapper.class.isInterface());
        assertTrue(ExamPaperMapper.class.isInterface());
        assertTrue(ExamPaperQuestionMapper.class.isInterface());
        assertTrue(ExamSessionMapper.class.isInterface());
        assertTrue(ExamSessionReceiverMapper.class.isInterface());
        assertTrue(AnswerSheetMapper.class.isInterface());
        assertTrue(AnswerItemMapper.class.isInterface());
        assertTrue(AnswerAccessLogMapper.class.isInterface());
    }
}
