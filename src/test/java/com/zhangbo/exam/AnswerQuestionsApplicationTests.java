package com.zhangbo.exam;

import com.zhangbo.exam.domain.category.service.CategoryService;
import com.zhangbo.exam.domain.category.mapper.DictCategoryMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerAccessLogMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerItemMapper;
import com.zhangbo.exam.domain.answer.mapper.AnswerSheetMapper;
import com.zhangbo.exam.domain.auth.mapper.SysMenuMapper;
import com.zhangbo.exam.domain.auth.mapper.SysRoleMapper;
import com.zhangbo.exam.domain.auth.mapper.SysRoleMenuMapper;
import com.zhangbo.exam.domain.auth.mapper.SysUserMapper;
import com.zhangbo.exam.domain.auth.mapper.SysUserRoleMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperPublishHistoryMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperRuleMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionMapper;
import com.zhangbo.exam.domain.paper.mapper.ExamPaperQuestionOptionMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionBankMapper;
import com.zhangbo.exam.domain.question.mapper.ImportJobMapper;
import com.zhangbo.exam.domain.question.mapper.ImportJobErrorMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionItemMapper;
import com.zhangbo.exam.domain.question.mapper.QuestionOptionMapper;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobMapper;
import com.zhangbo.exam.domain.report.mapper.ReportExportJobLogMapper;
import com.zhangbo.exam.domain.review.mapper.SubjectiveScoreRecordMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionMapper;
import com.zhangbo.exam.domain.session.mapper.ExamSessionReceiverMapper;
import com.zhangbo.exam.domain.session.mapper.SessionReceiverSendLogMapper;
import com.zhangbo.exam.domain.user.mapper.FeishuUserMapper;
import com.zhangbo.exam.feishu.service.FeishuAuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration"
})
class AnswerQuestionsApplicationTests {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private FeishuAuthService feishuAuthService;

    @MockBean
    private DictCategoryMapper dictCategoryMapper;

    @MockBean
    private FeishuUserMapper feishuUserMapper;

    @MockBean
    private SysUserMapper sysUserMapper;

    @MockBean
    private SysRoleMapper sysRoleMapper;

    @MockBean
    private SysMenuMapper sysMenuMapper;

    @MockBean
    private SysUserRoleMapper sysUserRoleMapper;

    @MockBean
    private SysRoleMenuMapper sysRoleMenuMapper;

    @MockBean
    private ExamSessionMapper examSessionMapper;

    @MockBean
    private ExamSessionReceiverMapper examSessionReceiverMapper;

    @MockBean
    private SessionReceiverSendLogMapper sessionReceiverSendLogMapper;

    @MockBean
    private ExamPaperMapper examPaperMapper;

    @MockBean
    private ExamPaperRuleMapper examPaperRuleMapper;

    @MockBean
    private ExamPaperPublishHistoryMapper examPaperPublishHistoryMapper;

    @MockBean
    private ExamPaperQuestionMapper examPaperQuestionMapper;

    @MockBean
    private ExamPaperQuestionOptionMapper examPaperQuestionOptionMapper;

    @MockBean
    private QuestionBankMapper questionBankMapper;

    @MockBean
    private ImportJobMapper importJobMapper;

    @MockBean
    private ImportJobErrorMapper importJobErrorMapper;

    @MockBean
    private QuestionItemMapper questionItemMapper;

    @MockBean
    private QuestionOptionMapper questionOptionMapper;

    @MockBean
    private ReportExportJobMapper reportExportJobMapper;

    @MockBean
    private ReportExportJobLogMapper reportExportJobLogMapper;

    @MockBean
    private AnswerSheetMapper answerSheetMapper;

    @MockBean
    private AnswerItemMapper answerItemMapper;

    @MockBean
    private AnswerAccessLogMapper answerAccessLogMapper;

    @MockBean
    private SubjectiveScoreRecordMapper subjectiveScoreRecordMapper;

    @Test
	void contextLoads() {
        assertNotNull(categoryService);
        assertNotNull(feishuAuthService);
	}
}
