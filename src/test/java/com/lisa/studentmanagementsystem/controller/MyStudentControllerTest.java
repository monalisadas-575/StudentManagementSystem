package com.lisa.studentmanagementsystem.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lisa.studentmanagementsystem.dto.AddressDTO;
import com.lisa.studentmanagementsystem.dto.PostStudentRequestDTO;
import com.lisa.studentmanagementsystem.service.MyStudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MyStudentController.class)
public class MyStudentControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    public MyStudentService myStudentService;

    @InjectMocks
    public MyStudentController myStudentController;

    @Autowired
    public ObjectMapper objectMapper;

    public static String path= "/v1/students";

    @BeforeEach
    public void initialSetUp(){
        Mockito.doNothing().when(myStudentService).addSingleStudent(any(PostStudentRequestDTO.class));
    }

    @Test
    public void testAddSingleStudent() throws Exception {
        PostStudentRequestDTO postStudentRequestDTO= new PostStudentRequestDTO();
        postStudentRequestDTO.setAge(10);
        postStudentRequestDTO.setName("asdf");
        postStudentRequestDTO.setStandard("12");
        postStudentRequestDTO.setAddressDTO(new AddressDTO("1",2L,"BA",123,"1"));

        mockMvc.perform(post(path +"/addSingleStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(postStudentRequestDTO)))
                .andExpect(status().isCreated());
    }

    @Test
    public void testAddSingleStudentWithException() throws Exception {
        Mockito.doThrow(new NumberFormatException()).when(myStudentService).addSingleStudent(any(PostStudentRequestDTO.class));

        PostStudentRequestDTO postStudentRequestDTO= new PostStudentRequestDTO();
        postStudentRequestDTO.setAge(10);
        postStudentRequestDTO.setName("asdf");
        postStudentRequestDTO.setStandard("12");
        postStudentRequestDTO.setAddressDTO(new AddressDTO("1",2L,"BA",123,"1"));

        mockMvc.perform(post(path +"/addSingleStudent")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(postStudentRequestDTO)))
                .andExpect(status().is5xxServerError());

    }

    @Test
    public void testAddSingleStudentWithServerException() throws Exception {
        PostStudentRequestDTO postStudentRequestDTO= new PostStudentRequestDTO();
        postStudentRequestDTO.setAge(10);
        postStudentRequestDTO.setName(null);
        postStudentRequestDTO.setStandard("12");
        postStudentRequestDTO.setAddressDTO(new AddressDTO("1",2L,"BA",123,"1"));

        mockMvc.perform(post(path +"/addSingleStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(postStudentRequestDTO)))
                .andExpect(status().is4xxClientError());

    }

    @Test
    public void testAddSingleStudentWithServer500Exception() throws Exception {
        mockMvc.perform(post(path +"/addSingleStudent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(null)))
                .andExpect(status().is5xxServerError());
    }

    @Test
    public void testAddSingleStudentWithClientException() throws Exception {
        mockMvc.perform(post(path +"/addSingleStudent")
                        .contentType(MediaType.APPLICATION_PDF_VALUE)
                        .content(objectMapper.writeValueAsString(null)))
                .andExpect(status().is4xxClientError());
    }
}
