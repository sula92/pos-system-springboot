package com.idet.pos.controller;

import com.idet.pos.dto.EmployeeDto;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("api/v1/employee")
public class EmployeeController {

    @PostMapping
    public EmployeeDto getEmployee(@RequestBody EmployeeDto employeeDto) {
        System.out.println("Received EmployeeDto: " + employeeDto);
        return employeeDto;

    }

    @GetMapping//localhost:
    public EmployeeDto getEmployee(@RequestParam Long id, @RequestParam String name) {
        EmployeeDto employeeDto = new EmployeeDto();
        employeeDto.setId(id);
        employeeDto.setName(name);

        employeeDto.getAdditionalProperties().put("department", "Sales");
        employeeDto.getAdditionalProperties().put("role", "Manager");
        employeeDto.getAdditionalProperties().put("location", "New York");

        System.out.println("Received EmployeeDto: " + employeeDto);
        return employeeDto;
    }

    @GetMapping("/public")
    public ResponseEntity<Map<String, Object>> getPublicEmployee(@RequestParam Long id, @RequestParam String name) {
        EmployeeDto employeeDto = new EmployeeDto();
        employeeDto.setId(id);
        employeeDto.setName(name);

        // Only include public properties
        employeeDto.getAdditionalProperties().put("department", "Sales");
        employeeDto.getAdditionalProperties().put("role", "Manager");
        employeeDto.getAdditionalProperties().put("location", "New York");

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", employeeDto.getId());
        response.put("name", employeeDto.getName());
        response.put("department", employeeDto.getAdditionalProperties().get("department"));
        System.out.println("Received Public EmployeeDto: " + employeeDto);

        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(response);
    }

    @GetMapping(value = "/admin", params = "version=1")
    public EmployeeDto getAdminEmployee(@RequestParam Long id, @RequestParam String name) {
        EmployeeDto employeeDto = new EmployeeDto();
        employeeDto.setId(id);
        employeeDto.setName(name);

        // Only include public properties
        employeeDto.getAdditionalProperties().put("department", "Sales");
        employeeDto.getAdditionalProperties().put("role", "Manager");
        employeeDto.getAdditionalProperties().put("location", "New York");

        System.out.println("Received Public EmployeeDto: " + employeeDto);
        return employeeDto;
    }

    ///api/v1/employee/admin?version=2
    @GetMapping(value = "/admin", params = "version=2")
    public EmployeeDto getAdminEmployeeV2(@RequestParam Long id, @RequestParam String name) {
        EmployeeDto employeeDto = new EmployeeDto();
        employeeDto.setId(id);
        employeeDto.setName(name);

        // Only include public properties
        employeeDto.getAdditionalProperties().put("department", "Sales");
        employeeDto.getAdditionalProperties().put("role", "Manager");
        employeeDto.getAdditionalProperties().put("location", "New York");

        System.out.println("Received Public EmployeeDto: " + employeeDto);
        return employeeDto;
    }

    @GetMapping(value = "/admin", headers = "X-API-VERSION=3")
    public EmployeeDto getAdminEmployeeV3(@RequestParam Long id, @RequestParam String name) {
        EmployeeDto employeeDto = new EmployeeDto();
        employeeDto.setId(id);
        employeeDto.setName(name);

        // Only include public properties
        employeeDto.getAdditionalProperties().put("department", "Sales");
        employeeDto.getAdditionalProperties().put("role", "Manager");
        employeeDto.getAdditionalProperties().put("location", "New York");

        System.out.println("Received Public EmployeeDto: " + employeeDto);
        return employeeDto;
    }

    @GetMapping(value = "/admin", produces = "application/vnd.company.employee-v4+json")
    public EmployeeDto getAdminEmployeeV4(@RequestParam Long id, @RequestParam String name) {
        EmployeeDto employeeDto = new EmployeeDto();
        employeeDto.setId(id);
        employeeDto.setName(name);

        // Only include public properties
        employeeDto.getAdditionalProperties().put("department", "Sales");
        employeeDto.getAdditionalProperties().put("role", "Manager");
        employeeDto.getAdditionalProperties().put("location", "New York");

        System.out.println("Received Public EmployeeDto: " + employeeDto);
        return employeeDto;
    }


}
