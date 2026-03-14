package com.aliakbar.community;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.ss.usermodel.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/members")
public class MemberController {

    private final MemberRepository memberRepository;

    public MemberController(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @GetMapping("/debug")
    @ResponseBody
    public String debug() {
        return "Controller Loaded";
    }

    @GetMapping
    public String members(Model model) {
        model.addAttribute("members", memberRepository.findAll());
        return "members";
    }

    @GetMapping("/add")
    public String addMemberForm(Model model) {
        model.addAttribute("member", new Member());
        return "add-member";
    }

    @PostMapping("/add")
    public String saveMember(@ModelAttribute("member") Member member) {
        memberRepository.save(member);
        return "redirect:/members";
    }

   @GetMapping("/test")
@ResponseBody
public String test() {
    return "<h1>Controller is working</h1>";
}

   @GetMapping("/edit/{id}")
public String editMemberForm(@PathVariable("id") Long id, Model model) {
    Member member = memberRepository.findById(id).orElse(null);
    if (member == null) {
        return "redirect:/members";
    }
    model.addAttribute("member", member);
    return "edit-member";
}

@PostMapping("/update")
public String updateMember(@ModelAttribute("member") Member member) {
    memberRepository.save(member);
    return "redirect:/members";
}
@GetMapping("/delete/{id}")
public String deleteMember(@PathVariable("id") Long id) {
    memberRepository.deleteById(id);
    return "redirect:/members";
}

@GetMapping("/search")
public String searchMembers(@RequestParam("keyword") String keyword, Model model) {
    if (keyword == null || keyword.trim().isEmpty()) {
        model.addAttribute("members", memberRepository.findAll());
    } else {
        model.addAttribute("members", memberRepository.findByNameContainingIgnoreCase(keyword));
    }
    return "members";
}

@GetMapping("/export")
public void exportToExcel(HttpServletResponse response) throws IOException {
    List<Member> members = memberRepository.findAll();
    
    try (Workbook workbook = new XSSFWorkbook()) {
        Sheet sheet = workbook.createSheet("Members");
        
        // Create header row
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("ID");
        headerRow.createCell(1).setCellValue("Name");
        headerRow.createCell(2).setCellValue("Email");
        headerRow.createCell(3).setCellValue("Jamaat");
        
        // Style header
        CellStyle headerStyle = workbook.createCellStyle();
        headerStyle.setFillForegroundColor(IndexedColors.BLUE.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        Font font = workbook.createFont();
        font.setColor(IndexedColors.WHITE.getIndex());
        font.setBold(true);
        headerStyle.setFont(font);
        
        for (int i = 0; i < 4; i++) {
            headerRow.getCell(i).setCellStyle(headerStyle);
        }
        
        // Add data rows
        int rowNum = 1;
        for (Member member : members) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(member.getId());
            row.createCell(1).setCellValue(member.getName());
            row.createCell(2).setCellValue(member.getEmail());
            row.createCell(3).setCellValue(member.getJamaat());
        }
        
        // Resize columns
        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }
        
        // Set response headers
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=members.xlsx");
        
        workbook.write(response.getOutputStream());
    }
}

}