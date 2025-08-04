package com.campus.canteen.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.canteen.entity.PostComment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 帖子评论Mapper接口
 */
@Mapper
public interface PostCommentMapper extends BaseMapper<PostComment> {
}
