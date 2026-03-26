package com.zhangbo.exam.app.controller;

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
import com.zhangbo.exam.app.vo.QuestionOptionVo;
import com.zhangbo.exam.app.vo.QuestionnaireResultVo;
import com.zhangbo.exam.app.service.AnswerService;
import com.zhangbo.exam.app.vo.AnswerSubmitResultVo;
import com.zhangbo.exam.app.vo.CurrentSheetVo;
import com.zhangbo.exam.app.vo.StartExamVo;
import com.zhangbo.exam.common.api.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/app")
public class AppAnswerController {

    private final AnswerService answerService;

    public AppAnswerController(AnswerService answerService) {
        this.answerService = answerService;
    }

    @PostMapping("/session/{sessionCode}/start")
    public ApiResponse<StartExamVo> start(@PathVariable String sessionCode) {
        return ApiResponse.success(answerService.start(sessionCode));
    }

    @PostMapping("/h5/session/{sessionCode}/start")
    public ApiResponse<H5StartAnswerVo> h5Start(@PathVariable String sessionCode,
                                                @RequestBody H5StartAnswerDto startAnswerDto) {
        return ApiResponse.success(answerService.h5Start(sessionCode, startAnswerDto));
    }

    @GetMapping(path = "/h5/session/{sessionCode}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter h5StreamQuestion(@PathVariable String sessionCode,
                                       @RequestParam Long sheetId) {
        H5InteractiveQuestionVo questionVo = answerService.h5CurrentQuestion(sessionCode, sheetId);
        SseEmitter emitter = new SseEmitter();
        CompletableFuture.runAsync(() -> streamQuestion(emitter, questionVo));
        return emitter;
    }

    @PostMapping(path = "/h5/answer/submit-current", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter h5SubmitCurrent(@RequestBody H5SubmitCurrentAnswerDto submitCurrentAnswerDto) {
        H5SubmitCurrentAnswerVo resultVo = answerService.h5SubmitCurrentAnswer(submitCurrentAnswerDto);
        SseEmitter emitter = new SseEmitter();
        CompletableFuture.runAsync(() -> streamAnswerFeedback(emitter, resultVo));
        return emitter;
    }

    @PostMapping("/h5/answer/confirm-next")
    public ApiResponse<H5ConfirmNextVo> h5ConfirmNext(@RequestBody H5ConfirmNextDto confirmNextDto) {
        return ApiResponse.success(answerService.h5ConfirmNext(confirmNextDto));
    }

    @GetMapping("/sheet/current/{sessionCode}")
    public ApiResponse<CurrentSheetVo> current(@PathVariable String sessionCode) {
        return ApiResponse.success(answerService.current(sessionCode));
    }

    @PostMapping("/answer/save")
    public ApiResponse<Integer> save(@RequestBody AnswerSaveDto saveDto) {
        return ApiResponse.success(answerService.save(saveDto));
    }

    @PostMapping("/answer/submit")
    public ApiResponse<AnswerSubmitResultVo> submit(@RequestBody AnswerSubmitDto submitDto) {
        return ApiResponse.success(answerService.submit(submitDto));
    }

    @GetMapping("/result/{sessionCode}")
    public ApiResponse<AnswerResultVo> result(@PathVariable String sessionCode) {
        return ApiResponse.success(answerService.result(sessionCode));
    }

    @GetMapping("/h5/result/{sessionCode}")
    public ApiResponse<H5AnswerResultVo> h5Result(@PathVariable String sessionCode,
                                                  @RequestParam Long sheetId) {
        return ApiResponse.success(answerService.h5Result(sessionCode, sheetId));
    }

    @GetMapping("/questionnaire/result/{sessionCode}")
    public ApiResponse<QuestionnaireResultVo> questionnaireResult(@PathVariable String sessionCode) {
        return ApiResponse.success(answerService.questionnaireResult(sessionCode));
    }

    private void streamQuestion(SseEmitter emitter, H5InteractiveQuestionVo questionVo) {
        try {
            emitter.send(SseEmitter.event()
                    .name("question_meta")
                    .data(Map.of(
                            "sheetId", questionVo.sheetId(),
                            "paperQuestionId", questionVo.paperQuestionId(),
                            "questionNo", questionVo.questionNo(),
                            "totalQuestionCount", questionVo.totalQuestionCount(),
                            "questionType", questionVo.questionType(),
                            "score", questionVo.score(),
                            "remainingSeconds", questionVo.remainingSeconds()
                    )));
            for (String chunk : splitText(questionVo.stem())) {
                emitter.send(SseEmitter.event().name("question_chunk").data(chunk));
            }
            for (QuestionOptionVo option : questionVo.options()) {
                emitter.send(SseEmitter.event().name("question_option").data(option));
            }
            emitter.complete();
        } catch (IOException exception) {
            emitter.completeWithError(exception);
        }
    }

    private void streamAnswerFeedback(SseEmitter emitter, H5SubmitCurrentAnswerVo resultVo) {
        try {
            emitter.send(SseEmitter.event()
                    .name("answer_meta")
                    .data(Map.of(
                            "sheetId", resultVo.sheetId(),
                            "paperQuestionId", resultVo.paperQuestionId(),
                            "hasNextQuestion", resultVo.hasNextQuestion(),
                            "manualReviewRequired", resultVo.manualReviewRequired()
                    )));
            for (String answer : resultVo.correctAnswers()) {
                emitter.send(SseEmitter.event().name("correct_answer_chunk").data(answer));
            }
            for (String chunk : splitText(resultVo.analysis())) {
                emitter.send(SseEmitter.event().name("analysis_chunk").data(chunk));
            }
            emitter.send(SseEmitter.event().name("score_chunk").data(resultVo.score()));
            emitter.complete();
        } catch (IOException exception) {
            emitter.completeWithError(exception);
        }
    }

    private List<String> splitText(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        List<String> chunks = new ArrayList<>();
        int chunkSize = 6;
        for (int index = 0; index < text.length(); index += chunkSize) {
            chunks.add(text.substring(index, Math.min(text.length(), index + chunkSize)));
        }
        return chunks;
    }
}
