package com.example.demo.service;

import com.example.demo.dto.EmployeeDTO;
import com.example.demo.entity.Employee;
import com.example.demo.exception.NotFoundException;
import com.example.demo.mapper.EmployeeMapper;
import com.example.demo.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeService employeeService;

    // ======= Test fixtures & constants =======
    private Employee employeeAlice;
    private Employee employeeBob;
    private EmployeeDTO dtoAlice;
    private EmployeeDTO dtoBob;

    private static final LocalDate DOB_ALICE = LocalDate.of(1999, 1, 1);
    private static final LocalDate DOB_BOB = LocalDate.of(1998, 2, 2);
    private static final LocalDate DOB_NEW = LocalDate.of(2000, 1, 1);

    @BeforeEach
    void setUp() {
        employeeAlice = new Employee();
        employeeAlice.setId(1);
        employeeAlice.setFirstname("Alice");
        employeeAlice.setLastname("Nguyen");
        employeeAlice.setBirthdate(DOB_ALICE);
        employeeAlice.setSupervisor(null);

        employeeBob = new Employee();
        employeeBob.setId(2);
        employeeBob.setFirstname("Bob");
        employeeBob.setLastname("Tran");
        employeeBob.setBirthdate(DOB_BOB);
        employeeBob.setSupervisor(1);

        dtoAlice = new EmployeeDTO(1, "Nguyen", "Alice", DOB_ALICE, null);
        dtoBob = new EmployeeDTO(2, "Tran", "Bob", DOB_BOB, 1);
    }

    // =========================================
    // getAllEmployees
    // =========================================
    @Test
    @DisplayName("getAllEmployees: trả về danh sách DTO khi có dữ liệu")
    void getAllEmployees_returnsList_whenEmployeesExist() {

        // Arrange
        when(employeeRepository.findAll()).thenReturn(List.of(employeeAlice, employeeBob));
        when(employeeMapper.toDTO(employeeAlice)).thenReturn(dtoAlice);
        when(employeeMapper.toDTO(employeeBob)).thenReturn(dtoBob);
        // Act
        List<EmployeeDTO> actual = employeeService.getAllEmployees();


        // Assert
        assertThat(actual).hasSize(2);
        assertThat(actual.get(0).getFirstname()).isEqualTo("Alice");
        assertThat(actual.get(1).getLastname()).isEqualTo("Tran");
        verify(employeeRepository).findAll();
        verify(employeeMapper, times(2)).toDTO(any(Employee.class));
        verifyNoMoreInteractions(employeeRepository, employeeMapper);
    }

    // =========================================
    // getEmployeeById
    // =========================================
    @Test
    @DisplayName("getEmployeeById: trả về DTO khi tìm thấy")
    void getEmployeeById_returnsDto_whenFound() {


        // Arrange
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employeeAlice));
        when(employeeMapper.toDTO(employeeAlice)).thenReturn(dtoAlice);
        // Act
        EmployeeDTO actual = employeeService.getEmployeeById(1);
        // Assert
        assertThat(actual.getId()).isEqualTo(1);
        assertThat(actual.getFirstname()).isEqualTo("Alice");
        verify(employeeRepository).findById(1);
        verify(employeeMapper).toDTO(employeeAlice);
        verifyNoMoreInteractions(employeeRepository, employeeMapper);
    }

    @Test
    @DisplayName("getEmployeeById: ném ResourceNotFoundException khi không tồn tại")
    void getEmployeeById_throwsNotFound_whenEmployeeMissing() {
        // Arrange
        when(employeeRepository.findById(999)).thenReturn(Optional.empty());
// Act & Assert
        assertThatThrownBy(() -> employeeService.getEmployeeById(999))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Not found with id: 999");
        verify(employeeRepository).findById(999);
        verifyNoMoreInteractions(employeeRepository);
        verifyNoInteractions(employeeMapper);
    }

    // =========================================
// createEmplloyee
    // =========================================
    @Test
    @DisplayName("createEmployee: trả về DTO sau khi lưu thành công")
    void createEmployee_returnsDto_whenValid() {
        // Arrange
        when(employeeMapper.toEntity(dtoAlice)).thenReturn(employeeAlice);

        when(employeeRepository.save(employeeAlice)).thenReturn(employeeAlice);
        when(employeeMapper.toDTO(employeeAlice)).thenReturn(dtoAlice);
        // Act
        EmployeeDTO actual = employeeService.createEmployee(dtoAlice);
        // Assert
        assertThat(actual.getId()).isEqualTo(1);
        verify(employeeMapper).toEntity(dtoAlice);
        verify(employeeRepository).save(employeeAlice);
        verify(employeeMapper).toDTO(employeeAlice);
        verifyNoMoreInteractions(employeeRepository, employeeMapper);
    }

    // =========================================
    // updateEmployee
// =========================================
    @Test
    @DisplayName("updateEmployee: cập nhật đúng các field và trả về DTO khi tìm thấy")
    void updateEmployee_returnsUpdatedDto_whenFound() {
        // Arrange
        when(employeeRepository.findById(2)).thenReturn(Optional.of(employeeBob));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employeeBob);
        when(employeeMapper.toDTO(employeeBob)).thenReturn(dtoBob);

        EmployeeDTO updateRequest = new EmployeeDTO(2, "Tran-New", "Bob-New", DOB_NEW, 123);
        // Captured = Employee object
        ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);

        // Act
        EmployeeDTO updated = employeeService.updateEmployee(2, updateRequest);

        // Assert
        assertThat(updated.getId()).isEqualTo(2);

        verify(employeeRepository).findById(2);
        verify(employeeRepository).save(employeeCaptor.capture());
        verify(employeeMapper).toDTO(employeeBob);
        verifyNoMoreInteractions(employeeRepository, employeeMapper);

        Employee captured = employeeCaptor.getValue();
        assertThat(captured.getLastname()).isEqualTo("Tran-New");
        assertThat(captured.getFirstname()).isEqualTo("Bob-New");
        assertThat(captured.getBirthdate()).isEqualTo(DOB_NEW);
        assertThat(captured.getSupervisor()).isEqualTo(123);
    }

    @Test
    @DisplayName("updateEmployee: ném ResourceNotFoundException khi không tìm thấy")
    void updateEmployee_throwsNotFound_whenEmployeeMissing() {
        // Arrange
        when(employeeRepository.findById(999)).thenReturn(Optional.empty());
        EmployeeDTO updateRequest = new EmployeeDTO(999, "A", "B", DOB_NEW, null);

        // Act & Assert
        assertThatThrownBy(() -> employeeService.updateEmployee(999, updateRequest))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Not found with id: 999");

        verify(employeeRepository).findById(999);
        verifyNoMoreInteractions(employeeRepository);
        verifyNoInteractions(employeeMapper);
    }

    // =========================================
// deleteEmployee
// =========================================
    @Test
    @DisplayName("deleteEmployee: xoá khi tồn tại")
    void deleteEmployee_deletes_whenExists() {
        // Arrange
        when(employeeRepository.existsById(1)).thenReturn(true);

        // Act
        employeeService.deleteEmployee(1);

        // Assert
        verify(employeeRepository).existsById(1);
        verify(employeeRepository).deleteById(1);
        verifyNoMoreInteractions(employeeRepository);
        verifyNoInteractions(employeeMapper);
    }

    @Test
    @DisplayName("deleteEmployee: ném ResourceNotFoundException khi không tồn tại")
    void deleteEmployee_throwsNotFound_whenMissing() {
        // Arrange
        when(employeeRepository.existsById(999)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> employeeService.deleteEmployee(999))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Not found with id: 999");

        verify(employeeRepository).existsById(999);
        verify(employeeRepository, never()).deleteById(anyInt());
        verifyNoMoreInteractions(employeeRepository);
        verifyNoInteractions(employeeMapper);
    }
}
