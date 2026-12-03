package com.team1.wine.controller;

import com.team1.wine.dto.LoginMember;
import com.team1.wine.dto.NoteForm;
import com.team1.wine.domain.TastingNote;
import com.team1.wine.service.NoteService;
import com.team1.wine.util.Db;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.Optional;

@Controller
public class NoteController {
    private final NoteService noteService;

    @Autowired
    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @GetMapping("/notes/my")
    public String myNotes(HttpSession session, HttpServletRequest request, Model model) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        model.addAttribute("loginMember", loginMember);
        model.addAttribute("notes", noteService.myNotes(loginMember.getId()));
        return "notes/my";
    }

    @GetMapping("/notes/new")
    public String newForm(@RequestParam Long wineId,
                          HttpSession session, HttpServletRequest request, Model model) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        model.addAttribute("loginMember", loginMember);
        NoteForm form = new NoteForm();
        form.setWineId(wineId);
        return showForm(form, null, model);
    }

    @PostMapping("/notes")
    public String create(@ModelAttribute("form") NoteForm form,
                         HttpSession session, HttpServletRequest request,
                         Model model, RedirectAttributes ra) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        model.addAttribute("loginMember", loginMember);
        String invalid = form.validate(true);
        if (invalid != null) {
            model.addAttribute("error", invalid);
            return showForm(form, null, model);
        }
        try {
            Long noteId = noteService.register(loginMember.getId(), form);
            ra.addFlashAttribute("message", "시음노트(ID " + noteId + ")가 등록되었습니다. 평균 별점이 자동으로 갱신됩니다.");
            return "redirect:/wines/" + form.getWineId();
        } catch (DataAccessException e) {
            model.addAttribute("error", Db.userMessage(e));
            return showForm(form, null, model);
        }
    }

    @GetMapping("/notes/{noteId}/edit")
    public String editForm(@PathVariable Long noteId,
                           HttpSession session, HttpServletRequest request,
                           Model model, RedirectAttributes ra) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        Optional<TastingNote> note = noteService.findOwned(noteId, loginMember.getId());
        if (note.isEmpty()) {
            ra.addFlashAttribute("error", "본인이 작성한 시음노트만 수정할 수 있습니다.");
            return "redirect:/notes/my";
        }
        model.addAttribute("loginMember", loginMember);
        TastingNote n = note.get();
        NoteForm form = new NoteForm();
        form.setWineId(n.getWineId());
        form.setSweetness(n.getSweetness());
        form.setAcidity(n.getAcidity());
        form.setBody(n.getBody());
        form.setTannin(n.getTannin());
        form.setRating(n.getRating());
        form.setComment(n.getComment());
        return showForm(form, noteId, model);
    }

    @PostMapping("/notes/{noteId}/edit")
    public String edit(@PathVariable Long noteId, @ModelAttribute("form") NoteForm form,
                       HttpSession session, HttpServletRequest request,
                       Model model, RedirectAttributes ra) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        model.addAttribute("loginMember", loginMember);
        String invalid = form.validate(false);
        if (invalid != null) {
            model.addAttribute("error", invalid);
            return showForm(form, noteId, model);
        }
        try {
            if (!noteService.update(noteId, loginMember.getId(), form)) {
                ra.addFlashAttribute("error", "본인이 작성한 시음노트만 수정할 수 있습니다.");
            } else {
                ra.addFlashAttribute("message", "시음노트(ID " + noteId + ")를 수정했습니다. 와인 평균 별점이 자동으로 다시 계산됩니다.");
            }
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", Db.userMessage(e));
        }
        return "redirect:/notes/my";
    }

    @PostMapping("/notes/{noteId}/delete")
    public String delete(@PathVariable Long noteId,
                         HttpSession session, HttpServletRequest request, RedirectAttributes ra) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        try {
            if (noteService.delete(noteId, loginMember.getId())) {
                ra.addFlashAttribute("message", "시음노트(ID " + noteId + ")를 삭제했습니다. 삭제 이력이 자동으로 보관됩니다.");
            } else {
                ra.addFlashAttribute("error", "본인이 작성한 시음노트만 삭제할 수 있습니다.");
            }
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", Db.userMessage(e));
        }
        return "redirect:/notes/my";
    }

    // 작성/수정 공용 템플릿 (noteId가 null이면 작성)
    private String showForm(NoteForm form, Long noteId, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("noteId", noteId);
        model.addAttribute("wine", noteService.findWine(form.getWineId()).orElse(null));
        if (noteId == null) {
            try {
                model.addAttribute("aromaGroups", noteService.aromasByCategory());
            } catch (DataAccessException e) {
                model.addAttribute("aromaGroups", Map.of());
                model.addAttribute("error", Db.userMessage(e));
            }
        }
        return "notes/form";
    }
}
