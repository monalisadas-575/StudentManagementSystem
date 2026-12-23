package com.lisa.studentmanagementsystem.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lisa.studentmanagementsystem.dto.AddressDTO;
import com.lisa.studentmanagementsystem.dto.GetStudentResponseDTO;
import com.lisa.studentmanagementsystem.dto.PostStudentRequestDTO;
import com.lisa.studentmanagementsystem.message.producers.StudentProducer;
import com.lisa.studentmanagementsystem.model.Address;
import com.lisa.studentmanagementsystem.model.Student;
import com.lisa.studentmanagementsystem.repository.MyAssignmentRepository;
import com.lisa.studentmanagementsystem.repository.MyStudentRepository;
import com.lisa.studentmanagementsystem.repository.MySubjectRepository;
import com.lisa.studentmanagementsystem.util.UniqueIdGeneratorUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
//@MockitoSettings(strictness = Strictness.LENIENT)
public class MyStudentServiceTest {

    @Mock
    public  MyStudentRepository myStudentRepository;
    @Mock
    public  MySubjectRepository mySubjectRepository;
    @Mock
    public  MyAssignmentRepository myAssignmentRepository;
    @Mock
    public  MyTutorialCourseService myTutorialCourseService;
    @Mock
    public  UniqueIdGeneratorUtil uniqueIdGeneratorUtil;
    @Mock
    public  StudentProducer studentProducer;
    @Autowired
    public  ObjectMapper objectMapper;
    @InjectMocks
    public MyStudentService myStudentService;

    @Captor
    private ArgumentCaptor<Student> studentArgumentCaptor;

    public PostStudentRequestDTO postStudentRequestDTO;
    public Student student;

    @BeforeEach
    public void setup(){

        postStudentRequestDTO= new PostStudentRequestDTO();
        postStudentRequestDTO.setAge(10);
        postStudentRequestDTO.setName("asdf");
        postStudentRequestDTO.setStandard("12");
        postStudentRequestDTO.setAddressDTO(new AddressDTO("1",2L,"BA",123,"1"));
        student= new Student();
        student.setName("ram");
        student.setRollId("123");
        student.setAddress(new Address(1L,"CTC",234L,"KA","560037","IN",student));


//        Mockito.doReturn(student).when(myStudentRepository).save(any(Student.class));
//        Mockito.doReturn(true).when(studentProducer).produceMessageForAddStudent(Mockito.eq("addstudent-out-0"),any(Student.class));


        ObjectMapper objectMapper= new ObjectMapper();
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        myStudentService= new MyStudentService(myStudentRepository,mySubjectRepository,myAssignmentRepository,myTutorialCourseService,
                uniqueIdGeneratorUtil,studentProducer,objectMapper);
    }

    @Test
    public void myTest(){
        Mockito.doReturn("123").when(uniqueIdGeneratorUtil).generateByApacheText(anyInt());
        myStudentService.addSingleStudent(postStudentRequestDTO);
        verify(myStudentRepository, times(1)).save(any(Student.class));
        verify(studentProducer, times(1)).produceMessageForAddStudent(anyString(),any(Student.class));
    }

    @Test
    public void myTest2(){
        Mockito.doReturn("123").when(uniqueIdGeneratorUtil).generateByApacheText(anyInt());
        myStudentService.addSingleStudent(postStudentRequestDTO);
        verify(myStudentRepository, times(1)).save(studentArgumentCaptor.capture());// TODO check this
        assertEquals("123",studentArgumentCaptor.getValue().getRollId());
        verify(studentProducer, times(1)).produceMessageForAddStudent(anyString(),any(Student.class));
    }

    @Test
    public void myTest1(){
        Mockito.doReturn("123").when(uniqueIdGeneratorUtil).generateByApacheText(anyInt());
        Mockito.doThrow(new RuntimeException()).when(myStudentRepository).save(any(Student.class));
        Assertions.assertThrows(RuntimeException.class, () ->myStudentService.addSingleStudent(postStudentRequestDTO));
        verify(studentProducer, times(0)).produceMessageForAddStudent(anyString(),any(Student.class));
    }

    @Test
    public void fetchAStudentByNameOrRollIdtest(){
        Mockito.doReturn(student).when(myStudentRepository).findByNameOrRollId(anyString(),anyString());
        GetStudentResponseDTO getStudentResponseDTO= myStudentService.fetchAStudentByNameOrRollId("ram","123");
        assertEquals("ram",getStudentResponseDTO.name);
    }

    @Test
    public void fetchAStudentByNameOrRollIdtestNullName(){
        GetStudentResponseDTO getStudentResponseDTO= myStudentService.fetchAStudentByNameOrRollId(null,"123");
        assertNull(getStudentResponseDTO);
    }
    @Test
    public void fetchStudentByNameOrRollIdBothNullTest(){
        GetStudentResponseDTO getStudentResponseDTO= myStudentService.fetchAStudentByNameOrRollId(null,null);
        assertNull(getStudentResponseDTO);

    }

    @Test
    public void addMultipleStudentTest(){
        Mockito.doReturn("123").when(uniqueIdGeneratorUtil).generateByApacheText(anyInt());
        PostStudentRequestDTO studentDTO1 = new PostStudentRequestDTO();
        studentDTO1.setAge(10);
        studentDTO1.setName("Ram");
        studentDTO1.setStandard("12");
        studentDTO1.setAddressDTO( new AddressDTO("1", 2L, "BA", 123, "1") );

        PostStudentRequestDTO studentDTO2 = new PostStudentRequestDTO();
        studentDTO2.setAge(11);
        studentDTO2.setName("Shyam");
        studentDTO2.setStandard("11");
        studentDTO2.setAddressDTO( new AddressDTO("2", 3L, "BCA", 456, "2") );

        List<PostStudentRequestDTO> studentDTO = Arrays.asList(studentDTO1,studentDTO2);
        myStudentService.addMultipleStudent(studentDTO);
        verify(uniqueIdGeneratorUtil,times(2)).generateByApacheText(anyInt());
        verify(myStudentRepository,times(2)).save(any(Student.class));
        verify(studentProducer,times(2))
                .produceMessageForAddStudent(eq("addstudent-out-0"),any(Student.class));
    }

    @Test
    public void fetchAllStudentTest(){
        Student student1 = new Student();
        student1.setName("Ram");
        student1.setAge(20);
        student1.setAddress(
                new Address(1L, "CTC", 234L, "KA", "560037", "IN", student1)
        );
        Student student2 = new Student();
        student2.setName("Shyam");
        student2.setAge(21);
        student2.setAddress(
                new Address(2L, "ABC", 456L, "KA", "560038", "IN", student2)
        );
        List<Student> students = Arrays.asList(student1,student2);
        Mockito.when(myStudentRepository.findAll()).thenReturn(students);

        List<GetStudentResponseDTO> result = myStudentService.fetchAllStudent();

        assertNotNull(result);
        assertEquals("Ram",result.get(0).name);
        assertEquals(20,result.get(0).age);

        assertEquals("Shyam",result.get(1).name);
        assertEquals(21,result.get(1).age);
        verify(myStudentRepository,times(1)).findAll();

    }

    @Test
    public void fetchAllStudentWhenNoStudentFoundTest(){
        Mockito.when(myStudentRepository.findAll()).thenReturn(Collections.emptyList());
        List<GetStudentResponseDTO> result = myStudentService.fetchAllStudent();
        assertNull(result);
        verify(myStudentRepository,times(1)).findAll();
    }
    @Test
    public void deleteStudentTest(){
        String id = "123";
        myStudentService.deleteStudent(id);
        verify(myStudentRepository,times(1)).deleteById(id);
    }

    public void fetchAllStudentSortedByTest(){

    }


}
