package com.zhangbo.exam.domain.session.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhangbo.exam.admin.vo.SessionSendCardBatchSummaryVo;
import com.zhangbo.exam.domain.session.entity.SessionReceiverSendLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface SessionReceiverSendLogMapper extends BaseMapper<SessionReceiverSendLogEntity> {

    @Select("""
            <script>
            SELECT COUNT(1)
            FROM (
                SELECT s.batch_no
                FROM session_receiver_send_log s
                WHERE s.batch_no IS NOT NULL
                <if test="sessionId != null">
                    AND s.session_id = #{sessionId}
                </if>
                <if test="batchNo != null and batchNo != ''">
                    AND s.batch_no LIKE CONCAT('%', #{batchNo}, '%')
                </if>
                <if test="createdAtFrom != null">
                    AND s.created_at <![CDATA[>=]]> #{createdAtFrom}
                </if>
                <if test="createdAtTo != null">
                    AND s.created_at <![CDATA[<=]]> #{createdAtTo}
                </if>
                GROUP BY s.batch_no
                HAVING 1 = 1
                <if test="hasFailed != null">
                    <choose>
                        <when test="hasFailed == true">
                            AND SUM(CASE WHEN s.success_flag = 0 THEN 1 ELSE 0 END) <![CDATA[>]]> 0
                        </when>
                        <otherwise>
                            AND SUM(CASE WHEN s.success_flag = 0 THEN 1 ELSE 0 END) = 0
                        </otherwise>
                    </choose>
                </if>
                <if test="errorCode != null">
                    AND (
                        SELECT t.error_code
                        FROM session_receiver_send_log t
                        WHERE t.batch_no = s.batch_no
                          AND t.success_flag = 0
                        ORDER BY t.created_at DESC, t.id DESC
                        LIMIT 1
                    ) = #{errorCode}
                </if>
                <if test="rawErrorCode != null and rawErrorCode != ''">
                    AND (
                        SELECT t.raw_error_code
                        FROM session_receiver_send_log t
                        WHERE t.batch_no = s.batch_no
                          AND t.success_flag = 0
                        ORDER BY t.created_at DESC, t.id DESC
                        LIMIT 1
                    ) = #{rawErrorCode}
                </if>
                <if test="batchStatus != null and batchStatus != ''">
                    AND (
                        CASE
                            WHEN SUM(CASE WHEN s.success_flag = 0 THEN 1 ELSE 0 END) = 0 THEN 'success'
                            ELSE 'partial_failed'
                        END
                    ) = #{batchStatus}
                </if>
            ) tmp
            </script>
            """)
    Long countBatchSummaries(@Param("sessionId") Long sessionId,
                             @Param("batchNo") String batchNo,
                             @Param("createdAtFrom") LocalDateTime createdAtFrom,
                             @Param("createdAtTo") LocalDateTime createdAtTo,
                             @Param("hasFailed") Boolean hasFailed,
                             @Param("errorCode") Integer errorCode,
                             @Param("rawErrorCode") String rawErrorCode,
                             @Param("batchStatus") String batchStatus);

    @Select("""
            <script>
            SELECT
                s.batch_no AS batchNo,
                MIN(s.session_id) AS sessionId,
                COUNT(1) AS totalCount,
                SUM(CASE WHEN s.success_flag = 1 THEN 1 ELSE 0 END) AS successCount,
                SUM(CASE WHEN s.success_flag = 0 THEN 1 ELSE 0 END) AS failedCount,
                CASE
                    WHEN SUM(CASE WHEN s.success_flag = 0 THEN 1 ELSE 0 END) = 0 THEN 'success'
                    ELSE 'partial_failed'
                END AS batchStatus,
                (
                    SELECT t.error_code
                    FROM session_receiver_send_log t
                    WHERE t.batch_no = s.batch_no
                      AND t.success_flag = 0
                    ORDER BY t.created_at DESC, t.id DESC
                    LIMIT 1
                ) AS latestErrorCode,
                (
                    SELECT t.raw_error_code
                    FROM session_receiver_send_log t
                    WHERE t.batch_no = s.batch_no
                      AND t.success_flag = 0
                    ORDER BY t.created_at DESC, t.id DESC
                    LIMIT 1
                ) AS latestRawErrorCode,
                (
                    SELECT t.error_message
                    FROM session_receiver_send_log t
                    WHERE t.batch_no = s.batch_no
                      AND t.success_flag = 0
                    ORDER BY t.created_at DESC, t.id DESC
                    LIMIT 1
                ) AS latestErrorMessage,
                MIN(s.created_at) AS startedAt,
                MAX(s.created_at) AS finishedAt
            FROM session_receiver_send_log s
            WHERE s.batch_no IS NOT NULL
            <if test="sessionId != null">
                AND s.session_id = #{sessionId}
            </if>
            <if test="batchNo != null and batchNo != ''">
                AND s.batch_no LIKE CONCAT('%', #{batchNo}, '%')
            </if>
            <if test="createdAtFrom != null">
                AND s.created_at <![CDATA[>=]]> #{createdAtFrom}
            </if>
            <if test="createdAtTo != null">
                AND s.created_at <![CDATA[<=]]> #{createdAtTo}
            </if>
            GROUP BY s.batch_no
            HAVING 1 = 1
            <if test="hasFailed != null">
                <choose>
                    <when test="hasFailed == true">
                        AND SUM(CASE WHEN s.success_flag = 0 THEN 1 ELSE 0 END) <![CDATA[>]]> 0
                    </when>
                    <otherwise>
                        AND SUM(CASE WHEN s.success_flag = 0 THEN 1 ELSE 0 END) = 0
                    </otherwise>
                </choose>
            </if>
            <if test="errorCode != null">
                AND (
                    SELECT t.error_code
                    FROM session_receiver_send_log t
                    WHERE t.batch_no = s.batch_no
                      AND t.success_flag = 0
                    ORDER BY t.created_at DESC, t.id DESC
                    LIMIT 1
                ) = #{errorCode}
            </if>
            <if test="rawErrorCode != null and rawErrorCode != ''">
                AND (
                    SELECT t.raw_error_code
                    FROM session_receiver_send_log t
                    WHERE t.batch_no = s.batch_no
                      AND t.success_flag = 0
                    ORDER BY t.created_at DESC, t.id DESC
                    LIMIT 1
                ) = #{rawErrorCode}
            </if>
            <if test="batchStatus != null and batchStatus != ''">
                AND (
                    CASE
                        WHEN SUM(CASE WHEN s.success_flag = 0 THEN 1 ELSE 0 END) = 0 THEN 'success'
                        ELSE 'partial_failed'
                    END
                ) = #{batchStatus}
            </if>
            ORDER BY MAX(s.created_at) DESC
            LIMIT #{offset}, #{pageSize}
            </script>
            """)
    List<SessionSendCardBatchSummaryVo> selectBatchSummaries(@Param("sessionId") Long sessionId,
                                                             @Param("batchNo") String batchNo,
                                                             @Param("createdAtFrom") LocalDateTime createdAtFrom,
                                                             @Param("createdAtTo") LocalDateTime createdAtTo,
                                                             @Param("hasFailed") Boolean hasFailed,
                                                             @Param("errorCode") Integer errorCode,
                                                             @Param("rawErrorCode") String rawErrorCode,
                                                             @Param("batchStatus") String batchStatus,
                                                             @Param("offset") Long offset,
                                                             @Param("pageSize") Long pageSize);
}
