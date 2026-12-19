package ru.memman.controllers;

import ru.memman.dtos.ContactDto;
import ru.memman.dtos.RecipientDto;
import ru.memman.service.ContactService;
import ru.memman.service.OnlineService;
import ru.memman.service.RealManService;
import ru.memman.service.TokenService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/contact/contact")
@AllArgsConstructor
public class ContactController {
    private TokenService tokenService;
    private RealManService realManService;
    private ContactService contactService;
    private OnlineService onlineService;

    @PostMapping("/add")
    public void addContact(@RequestBody String externId){
        realManService.addContactToOwner((String)tokenService.getTokenUser().getClaims().get("sub"), externId);
    }
    @GetMapping("/get")
    public List<ContactDto> getContacts(){
        return onlineService.getContactsDto((String)tokenService.getTokenUser().getClaims().get("sub"));
    }
    @GetMapping("/getLocals/{uuid}")
    public List<ContactDto> getContactLocals(@PathVariable("uuid") String externId){
        return contactService.getContactLocals((String)tokenService.getTokenUser().getClaims().get("sub"),externId);
    }
    @PostMapping("/edit")
    public void editContact(@RequestBody List<ContactDto> contactDtoList){
      contactService.editContact((String)tokenService.getTokenUser().getClaims().get("sub"), contactDtoList);
    }
    @GetMapping("/access/{uuid}")
    public boolean getAccessContact(@PathVariable("uuid") String uuid){
        return contactService.getAccessContact((String)tokenService.getTokenUser().getClaims().get("sub"),uuid);
    }
    @PostMapping("/remove")
    public void removeContact(@RequestBody ContactDto contactDto){
        contactService.removeContact((String)tokenService.getTokenUser().getClaims().get("sub"), contactDto);
    }
}
