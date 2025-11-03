package com.xuecheng.content.service;

import com.xuecheng.base.model.PageParams;
import com.xuecheng.base.model.PageResult;
import com.xuecheng.content.model.dto.AddCourseDto;
import com.xuecheng.content.model.dto.CourseBaseInfoDto;
import com.xuecheng.content.model.dto.EditCourseDto;
import com.xuecheng.content.model.dto.QueryCourseParamsDto;
import com.xuecheng.content.model.po.CourseBase;

/*
 * @description 课程基本信息管理业务接口
 * @author Mr.M
 * @date 2022/9/6 21:42
 * @version 1.0
*/


public interface CourseBaseInfoService  {
PageResult<CourseBase> queryCourseBaseList(PageParams pageParams, QueryCourseParamsDto queryCourseParamsDto);


 CourseBaseInfoDto createCourseBase(Long companyId, AddCourseDto addCourseDto);

 /**
  * @description 根据id查询课程基本信息
  * @param courseId  课程id
  * @return com.xuecheng.content.model.dto.CourseBaseInfoDto
  * @author Mr.M
  * @date 2022/10/9 8:13
  */
 public CourseBaseInfoDto getCourseBaseInfo(Long courseId);

 //修改课程比新增多一个companyid
  /** @param dto  课程信息
 * @return com.xuecheng.content.model.dto.CourseBaseInfoDto
 * @author Mr.M
 * @date 2022/9/8 21:04
         */
 public CourseBaseInfoDto updateCourseBase(Long companyId, EditCourseDto dto);
 }