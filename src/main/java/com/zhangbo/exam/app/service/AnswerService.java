package com.zhangbo.exam.app.service;

import com.zhangbo.exam.app.dto.AnswerSaveDto;
import com.zhangbo.exam.app.dto.AnswerSubmitDto;
import com.zhangbo.exam.app.dto.H5ConfirmNextDto;
import com.zhangbo.exam.app.dto.H5StartAnswerDto;
import com.zhangbo.exam.app.dto.H5SubmitCurrentAnswerDto;
import com.zhangbo.exam.app.vo.AnswerResultVo;
import com.zhangbo.exam.app.vo.AnswerSubmitResultVo;
import com.zhangbo.exam.app.vo.CurrentSheetVo;
import com.zhangbo.exam.app.vo.H5AnswerResultVo;
import com.zhangbo.exam.app.vo.H5ConfirmNextVo;
import com.zhangbo.exam.app.vo.H5InteractiveQuestionVo;
import com.zhangbo.exam.app.vo.H5StartAnswerVo;
import com.zhangbo.exam.app.vo.H5SubmitCurrentAnswerVo;
import com.zhangbo.exam.app.vo.QuestionnaireResultVo;
import com.zhangbo.exam.app.vo.StartExamVo;

public interface AnswerService {

    StartExamVo start(String sessionCode);

    H5StartAnswerVo h5Start(String sessionCode, H5StartAnswerDto startAnswerDto);

    H5InteractiveQuestionVo h5CurrentQuestion(String sessionCode, Long sheetId);

    H5SubmitCurrentAnswerVo h5SubmitCurrentAnswer(H5SubmitCurrentAnswerDto submitCurrentAnswerDto);

    H5ConfirmNextVo h5ConfirmNext(H5ConfirmNextDto confirmNextDto);

    H5AnswerResultVo h5Result(String sessionCode, Long sheetId);

    CurrentSheetVo current(String sessionCode);

    Integer save(AnswerSaveDto saveDto);

    AnswerSubmitResultVo submit(AnswerSubmitDto submitDto);

    AnswerResultVo result(String sessionCode);

    QuestionnaireResultVo questionnaireResult(String sessionCode);
}
