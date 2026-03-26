package com.zhangbo.exam.app;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zhangbo.exam.app.controller.AppAnswerController;
import com.zhangbo.exam.app.dto.AnswerSaveDto;
import com.zhangbo.exam.app.dto.AnswerSubmitDto;
import com.zhangbo.exam.app.dto.H5ConfirmNextDto;
import com.zhangbo.exam.app.dto.H5StartAnswerDto;
import com.zhangbo.exam.app.dto.H5SubmitCurrentAnswerDto;
import com.zhangbo.exam.app.vo.AnswerResultVo;
import com.zhangbo.exam.app.vo.H5AnswerResultVo;
import com.zhangbo.exam.app.vo.H5ConfirmNextVo;
import com.zhangbo.exam.app.vo.H5InteractiveQuestionVo;
import com.zhangbo.exam.app.vo.H5StartAnswerVo;
import com.zhangbo.exam.app.vo.H5SubmitCurrentAnswerVo;
import com.zhangbo.exam.app.vo.QuestionnaireResultVo;
import com.zhangbo.exam.app.service.AnswerService;
import com.zhangbo.exam.app.vo.AnswerSubmitResultVo;
import com.zhangbo.exam.app.vo.CurrentSheetVo;
import com.zhangbo.exam.app.vo.QuestionItemVo;
import com.zhangbo.exam.app.vo.QuestionOptionVo;
import com.zhangbo.exam.app.vo.StartExamVo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppAnswerController.class)
class AppAnswerControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AnswerService answerService;

    @Test
    void shouldStartExam() throws Exception {
        StartExamVo startExamVo = new StartExamVo(
                9001L,
                "2026-03-23T15:00:00",
                "2026-03-23T15:30:00",
                30,
                "exam",
                List.of(new QuestionItemVo(
                        1L, "single", 1, "题目一", 5, true,
                        List.of(new QuestionOptionVo("A", "选项A")),
                        List.of()
                ))
        );
        when(answerService.start(eq("S001"))).thenReturn(startExamVo);

        mockMvc.perform(post("/app/session/S001/start"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sheetId").value(9001))
                .andExpect(jsonPath("$.data.questions[0].questionType").value("single"))
                .andExpect(jsonPath("$.data.questions[0].options[0].key").value("A"));
    }

    @Test
    void shouldStartH5Answer() throws Exception {
        when(answerService.h5Start(eq("S001"), any(H5StartAnswerDto.class))).thenReturn(
                new H5StartAnswerVo(
                        9901L,
                        "李四",
                        "13800138000",
                        "2026-03-24T16:20:00",
                        "2026-03-24T16:50:00",
                        true
                )
        );

        mockMvc.perform(post("/app/h5/session/S001/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new H5StartAnswerDto("李四", "13800138000")
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sheetId").value(9901))
                .andExpect(jsonPath("$.data.name").value("李四"))
                .andExpect(jsonPath("$.data.mobile").value("13800138000"))
                .andExpect(jsonPath("$.data.interactiveMode").value(true));
    }

    @Test
    void shouldStreamCurrentH5Question() throws Exception {
        when(answerService.h5CurrentQuestion(eq("S001"), eq(9901L))).thenReturn(
                new H5InteractiveQuestionVo(
                        9901L,
                        2L,
                        1,
                        3,
                        "single",
                        "题目二",
                        5,
                        List.of(
                                new QuestionOptionVo("A", "选项A"),
                                new QuestionOptionVo("B", "选项B")
                        ),
                        1200L
                )
        );

        MvcResult mvcResult = mockMvc.perform(get("/app/h5/session/S001/stream")
                        .param("sheetId", "9901"))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:question_meta")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"paperQuestionId\":2")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:question_option")));
    }

    @Test
    void shouldSubmitCurrentH5AnswerAndReturnSseFeedback() throws Exception {
        when(answerService.h5SubmitCurrentAnswer(any(H5SubmitCurrentAnswerDto.class))).thenReturn(
                new H5SubmitCurrentAnswerVo(
                        9901L,
                        2L,
                        List.of("B"),
                        "这是解析",
                        5,
                        true,
                        false
                )
        );

        MvcResult mvcResult = mockMvc.perform(post("/app/h5/answer/submit-current")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new H5SubmitCurrentAnswerDto("S001", 9901L, 2L, "single", List.of("B"))
                        )))
                .andExpect(request().asyncStarted())
                .andReturn();

        mockMvc.perform(asyncDispatch(mvcResult))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:answer_meta")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:analysis_chunk")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("event:score_chunk")));
    }

    @Test
    void shouldConfirmNextH5Question() throws Exception {
        when(answerService.h5ConfirmNext(any(H5ConfirmNextDto.class))).thenReturn(
                new H5ConfirmNextVo(9901L, 1, true, false)
        );

        mockMvc.perform(post("/app/h5/answer/confirm-next")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new H5ConfirmNextDto("S001", 9901L))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sheetId").value(9901))
                .andExpect(jsonPath("$.data.currentQuestionIndex").value(1))
                .andExpect(jsonPath("$.data.hasNextQuestion").value(true))
                .andExpect(jsonPath("$.data.finished").value(false));
    }

    @Test
    void shouldReturnCurrentSheet() throws Exception {
        CurrentSheetVo currentSheetVo = new CurrentSheetVo(
                9001L,
                "answering",
                "2026-03-23T15:00:00",
                "2026-03-23T15:30:00",
                "2026-03-23T15:10:00",
                List.of(new QuestionItemVo(
                        1L, "single", 1, "题目一", 5, true,
                        List.of(new QuestionOptionVo("A", "选项A")),
                        List.of("A")
                ))
        );
        when(answerService.current(eq("S001"))).thenReturn(currentSheetVo);

        mockMvc.perform(get("/app/sheet/current/S001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sheetId").value(9001))
                .andExpect(jsonPath("$.data.sheetStatus").value("answering"))
                .andExpect(jsonPath("$.data.questions[0].userAnswer[0]").value("A"));
    }

    @Test
    void shouldSaveAnswers() throws Exception {
        when(answerService.save(any(AnswerSaveDto.class))).thenReturn(2);

        mockMvc.perform(post("/app/answer/save")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new AnswerSaveDto(9001L, List.of(new AnswerSaveDto.AnswerItem(1L, "single", List.of("A"))))
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data").value(2));
    }

    @Test
    void shouldSubmitAnswerSheet() throws Exception {
        when(answerService.submit(any(AnswerSubmitDto.class))).thenReturn(
                new AnswerSubmitResultVo(9001L, "submitted", 68, 0, 68, true, true)
        );

        mockMvc.perform(post("/app/answer/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AnswerSubmitDto(9001L, "normal"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sheetStatus").value("submitted"))
                .andExpect(jsonPath("$.data.finalScore").value(68));
    }

    @Test
    void shouldReturnAnswerResult() throws Exception {
        when(answerService.result(eq("S001"))).thenReturn(
                new AnswerResultVo(9001L, "reviewing", 68, 0, 68, true, true, "2026-03-23T16:30:00")
        );

        mockMvc.perform(get("/app/result/S001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sheetId").value(9001))
                .andExpect(jsonPath("$.data.reviewPending").value(true))
                .andExpect(jsonPath("$.data.submitTime").value("2026-03-23T16:30:00"));
    }

    @Test
    void shouldReturnQuestionnaireResult() throws Exception {
        when(answerService.questionnaireResult(eq("Q001"))).thenReturn(
                new QuestionnaireResultVo(9101L, "finished", true, "2026-03-23T17:00:00")
        );

        mockMvc.perform(get("/app/questionnaire/result/Q001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sheetId").value(9101))
                .andExpect(jsonPath("$.data.submitted").value(true))
                .andExpect(jsonPath("$.data.submitTime").value("2026-03-23T17:00:00"));
    }

    @Test
    void shouldReturnH5AnswerResult() throws Exception {
        when(answerService.h5Result(eq("S001"), eq(9901L))).thenReturn(
                new H5AnswerResultVo(
                        9901L,
                        "李四",
                        "13800138000",
                        "finished",
                        15,
                        0,
                        15,
                        false,
                        "2026-03-24T17:30:00"
                )
        );

        mockMvc.perform(get("/app/h5/result/S001")
                        .param("sheetId", "9901"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.sheetId").value(9901))
                .andExpect(jsonPath("$.data.name").value("李四"))
                .andExpect(jsonPath("$.data.mobile").value("13800138000"))
                .andExpect(jsonPath("$.data.finalScore").value(15));
    }
}
