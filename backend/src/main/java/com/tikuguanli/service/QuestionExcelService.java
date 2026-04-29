package com.tikuguanli.service;

import com.tikuguanli.entity.Question;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

public interface QuestionExcelService {

    void exportQuestions(HttpServletResponse response, List<Question> questions);

    List<Question> importQuestions(MultipartFile file);

    void downloadTemplate(HttpServletResponse response);
}
