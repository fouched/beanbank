package com.apex.beanbank.account.internal;

import com.apex.beanbank.security.ApexUserPrincipal;
import com.apex.beanbank.security.HasPermission;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
class AccountController {

    private final AccountService accountService;

    AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/me")
    @HasPermission("account.read.own")
    List<AccountResponse> getMyAccounts(@AuthenticationPrincipal ApexUserPrincipal principal) {
        return accountService.getAccountsForUser(principal.userId()).stream()
                .map(AccountResponse::from)
                .toList();
    }

    @GetMapping("/{accountNumber}")
    @HasPermission("account.read.own")
    AccountResponse getMyAccountByNumber(
            @PathVariable String accountNumber,
            @AuthenticationPrincipal ApexUserPrincipal principal
    ) {
        Account account = accountService.getOwnedAccount(accountNumber, principal.userId());
        return AccountResponse.from(account);
    }

    @GetMapping("/search")
    @HasPermission("account.search")
    List<AccountResponse> searchAccounts(
            @RequestParam(required = false) String accountNumber,
            @RequestParam(required = false) String email
    ) {
        return accountService.search(accountNumber, email).stream()
                .map(AccountResponse::from)
                .toList();
    }

    @GetMapping
    @HasPermission("account.read.all")
    Page<AccountResponse> getAllAccounts(@PageableDefault(size = 20) Pageable pageable) {
        return accountService.getAll(pageable).map(AccountResponse::from);
    }

    @PatchMapping("/{accountNumber}/status")
    @HasPermission("account.update")
    AccountResponse changeAccountStatus(
            @PathVariable String accountNumber,
            @Valid @RequestBody ChangeAccountStatusRequest request
    ) {
        Account updated = accountService.changeStatus(accountNumber, request.status());
        return AccountResponse.from(updated);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    ProblemDetail handleNotFound(AccountNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Account Not Found");
        problem.setType(URI.create("https://beanbank.apex"));
        return problem;
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    ProblemDetail handleBadRequest(RuntimeException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid Account Operation");
        problem.setType(URI.create("https://beanbank.apex"));
        return problem;
    }
}
