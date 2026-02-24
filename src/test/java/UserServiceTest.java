import org.example.model.User;
import org.example.repository.UserRepository;
import org.example.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;
    private User validUser;

    @BeforeEach
    void setUp() {
        userRepository = new UserRepository();
        userService = new UserService(userRepository);
        
        validUser = new User();
        validUser.setName("João Silva");
        validUser.setGender("Masculino");
        validUser.setRg("123456789");
        validUser.setCpf("12345678909");
        validUser.setPhone("(11) 98765-4321");
        validUser.setAddress("Rua Principal, 123");
        validUser.setBirthDate("15/03/1990");
        validUser.setEmail("joao.silva@email.com");
        validUser.setPassword("Senha@123");
        validUser.setDocumentPhotoPath("/path/to/document.jpg");
        validUser.setCrm("123456");
    }

    @Test
    @DisplayName("TC001 - Cadastro de usuário paciente bem sucedido")
    void tc001_shouldRegisterPatientSuccessfully() {
        User registered = userService.createUser(validUser);

        assertNotNull(registered.getId(), "ID deve ser gerado");
        assertEquals("João Silva", registered.getName());
        assertEquals("joao.silva@email.com", registered.getEmail());
        assertEquals("Senha@123", registered.getPassword());

        assertTrue(userRepository.findByEmail("joao.silva@email.com").isPresent());
        assertTrue(userRepository.findByCpf("12345678909").isPresent());
    }

    @Test
    @DisplayName("TC002 - Cadastro de Médico com Sucesso")
    void tc002_shouldRegisterMedicSuccessfully() {
        User medic = new User();
        medic.setName("Dr. Lucas Moura");
        medic.setGender("Masculino");
        medic.setRg("66778899");
        medic.setCpf("34567890175");
        medic.setPhone("(11) 99999-9999");
        medic.setAddress("Rua A, 123");
        medic.setBirthDate("01/01/1980");
        medic.setEmail("lucas.moura@medico.com");
        medic.setPassword("Medico@123");
        medic.setDocumentPhotoPath("imagem.png");
        medic.setCrm("9876543");

        User registered = userService.createUser(medic);

        assertNotNull(registered.getId(), "ID deve ser gerado");
        assertEquals("Dr. Lucas Moura", registered.getName());
        assertEquals("lucas.moura@medico.com", registered.getEmail());
        assertTrue(userRepository.findByEmail("lucas.moura@medico.com").isPresent());
    }

    @Test
    @DisplayName("TC003 - Cadastro falha quando CPF já está cadastrado")
    void tc003_shouldFailWhenCpfAlreadyExists() {
        userService.createUser(validUser);

        User duplicate = new User();
        duplicate.setName("Outro Usuário");
        duplicate.setCpf("12345678909");
        duplicate.setEmail("outro@email.com");
        duplicate.setPhone("(11) 99999-9999");
        duplicate.setPassword("Senha@456");
        duplicate.setGender("Feminino");
        duplicate.setRg("987654321");
        duplicate.setAddress("Rua B, 456");
        duplicate.setBirthDate("15/03/1990");
        duplicate.setDocumentPhotoPath("documento.jpg");
        duplicate.setCrm("654321");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(duplicate)
        );

        assertEquals("CPF already registered", ex.getMessage());
    }

    @Test
    @DisplayName("TC004 - Cadastro falha quando CRM for inválido")
    void tc004_shouldFailWhenCrmIsInvalid() {
        User user = new User();
        user.setName("Médico Teste CRM");
        user.setGender("Masculino");
        user.setRg("56778899");
        user.setCpf("98765432100");
        user.setPhone("(21) 99999-8888");
        user.setAddress("Rua B, 456");
        user.setBirthDate("15/05/1985");
        user.setEmail("medico.crm.invalido@medico.com");
        user.setPassword("Senha@123");
        user.setDocumentPhotoPath("documento.jpg");
        user.setCrm("1234567"); 

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );
        assertTrue(ex.getMessage().contains("CRM") || ex.getMessage().contains("invalid"));
    }


    @Test
    @DisplayName("TC005 - Validação rejeita foto borrada e solicita reenvio")
    void tc005_shouldFailWhenDocumentPhotoIsBlurred() {
        User user = new User();
        user.setName("Usuário Foto Borrada");
        user.setGender("Feminino");
        user.setRg("12345678");
        user.setCpf("54321987628");
        user.setPhone("(31) 98888-7777");
        user.setAddress("Rua C, 789");
        user.setBirthDate("20/08/1992");
        user.setEmail("foto.borrada@email.com");
        user.setPassword("Senha@123");
        user.setDocumentPhotoPath("documento_borrado.jpg");
        user.setCrm("654321");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );
        assertTrue(ex.getMessage().contains("blurred") || ex.getMessage().contains("clear"));
    }

   
    @Test
    @DisplayName("TC006 - Cadastro falha quando nome está vazio")
    void tc006_shouldFailWhenNameIsBlank() {
        validUser.setName("   ");
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("Name is required", ex.getMessage());
    }


    @Test
    @DisplayName("TC007 - Cadastro falha quando gênero está vazio")
    void tc007_shouldFailWhenGenderIsBlank() {
        validUser.setGender(null);
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("Gender is required", ex.getMessage());
    }

    @Test
    @DisplayName("TC008 - Cadastro falha quando RG está vazio")
    void tc008_shouldFailWhenRgIsBlank() {
        validUser.setRg("   ");
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("RG is required", ex.getMessage());
    }

 
    @Test
    @DisplayName("TC009 - Cadastro falha quando CPF está vazio")
    void tc009_shouldFailWhenCpfIsBlank() {
        validUser.setCpf(null);
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("CPF is required", ex.getMessage());
    }

  
    @Test
    @DisplayName("TC010 - Cadastro falha quando telefone está vazio")
    void tc010_shouldFailWhenPhoneIsBlank() {
        validUser.setPhone(null);
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("Phone is required", ex.getMessage());
    }

   
    @Test
    @DisplayName("TC011 - Cadastro falha quando endereço está vazio")
    void tc011_shouldFailWhenAddressIsBlank() {
        validUser.setAddress("   ");
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("Address is required", ex.getMessage());
    }

   
    @Test
    @DisplayName("TC012 - Cadastro falha quando data de nascimento está vazia")
    void tc012_shouldFailWhenBirthDateIsBlank() {
        validUser.setBirthDate(null);
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("Birth date is required", ex.getMessage());
    }


    @Test
    @DisplayName("TC013 - Cadastro falha quando email está vazio")
    void tc013_shouldFailWhenEmailIsBlank() {
        validUser.setEmail(null);
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("Email is required", ex.getMessage());
    }

  
    @Test
    @DisplayName("TC014 - Cadastro falha quando senha está vazia")
    void tc014_shouldFailWhenPasswordIsBlank() {
        validUser.setPassword("   ");
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("Password is required", ex.getMessage());
    }


    @Test
    @DisplayName("TC015 - Cadastro falha quando não anexar foto do documento")
    void tc015_shouldFailWhenDocumentPhotoIsMissing() {
        validUser.setDocumentPhotoPath(null);
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(validUser)
        );
        assertEquals("Document photo is required", ex.getMessage());
    }

    @Test
    @DisplayName("TC046 - Cadastro falha quando campo CRM está em branco")
    void tc046_shouldFailWhenCrmIsBlank() {
        User user = new User();
        user.setName("José Ruan");
        user.setGender("Masculino");
        user.setRg("56778899");
        user.setCpf("87654321005");
        user.setPhone("(81) 98787-2438");
        user.setAddress("Rua A, 123");
        user.setBirthDate("06/05/1995");
        user.setEmail("lucas.moura@medico.com");
        user.setPassword("Senha@123");
        user.setDocumentPhotoPath("imagem.png");
        user.setCrm("");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );
        assertEquals("CRM is required", ex.getMessage());
    }

    @Test
    @DisplayName("TC047 - Cadastro falha quando senha não segue regras mínimas de complexidade")
    void tc047_shouldFailWhenPasswordIsInvalid() {
        User user = new User();
        user.setName("José Ruan");
        user.setGender("Masculino");
        user.setRg("56778899");
        user.setCpf("87654321007");
        user.setPhone("(81) 98787-2438");
        user.setAddress("Rua A, 123");
        user.setBirthDate("06/05/1995");
        user.setEmail("lucas.moura.senha@medico.com");
        user.setPassword("123");
        user.setDocumentPhotoPath("imagem.png");
        user.setCrm("123456");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(user)
        );
        String message = ex.getMessage().toLowerCase();
        assertTrue(message.contains("password"), "Erro deve mencionar 'password': " + message);
    }



    @Test
    @DisplayName("TC016 - Login realizado com sucesso com credenciais corretas")
    void tc016_shouldLoginSuccessfullyWithCorrectCredentials() {

        User saved = userService.createUser(validUser);

        Optional<User> authenticated = userService.authenticate(
                validUser.getEmail(),
                validUser.getPassword()
        );

        // Then
        assertTrue(authenticated.isPresent(), "Usuário deveria ser autenticado");
        assertEquals(saved.getId(), authenticated.get().getId());
        assertEquals("João Silva", authenticated.get().getName());
        assertEquals(validUser.getEmail(), authenticated.get().getEmail());
    }

    @Test
    @DisplayName("TC017 - Login falha quando email não existe")
    void tc017_shouldFailLoginWhenEmailDoesNotExist() {
        Optional<User> authenticated = userService.authenticate(
                "naoexiste@email.com",
                "qualquer123"
        );

        assertFalse(authenticated.isPresent(), "Não deveria autenticar com email inexistente");
    }

    @Test
    @DisplayName("TC018 - Login falha quando senha está incorreta")
    void tc018_shouldFailLoginWhenPasswordIsWrong() {
        userService.createUser(validUser);

        Optional<User> authenticated = userService.authenticate(
                validUser.getEmail(),
                "SenhaErrada@999"
        );

        assertFalse(authenticated.isPresent(), "Não deveria autenticar com senha incorreta");
    }

    @Test
    @DisplayName("TC019 - Login falha quando email está em branco")
    void tc019_shouldFailLoginWhenEmailIsBlank() {
        Optional<User> authenticated = userService.authenticate(
                "   ",
                validUser.getPassword()
        );

        assertFalse(authenticated.isPresent(), "Não deveria autenticar com email em branco");
    }

    @Test
    @DisplayName("TC020 - Login falha quando senha está em branco")
    void tc020_shouldFailLoginWhenPasswordIsBlank() {
        Optional<User> authenticated = userService.authenticate(
                validUser.getEmail(),
                null
        );

        assertFalse(authenticated.isPresent(), "Não deveria autenticar com senha nula");
    }

    @Test
    @DisplayName("TC021 - Login falha quando ambos email e senha estão em branco")
    void tc021_shouldFailLoginWhenBothAreBlank() {
        Optional<User> authenticated = userService.authenticate("", "");

        assertFalse(authenticated.isPresent());
    }

    @Test
    @DisplayName("TC022 - Login case-sensitive no email (falha se maiúsculas diferentes)")
    void tc022_shouldFailLoginWhenEmailCaseDoesNotMatch() {
        userService.createUser(validUser);

        Optional<User> authenticated = userService.authenticate(
                "Joao.Silva@Email.com",  // diferente de joao.silva@email.com
                validUser.getPassword()
        );

        assertFalse(authenticated.isPresent(), "Email deve ser case-sensitive");
    }

    @Test
    @DisplayName("TC023 - Login case-sensitive na senha (falha se maiúsculas diferentes)")
    void tc023_shouldFailLoginWhenPasswordCaseDoesNotMatch() {
        userService.createUser(validUser);

        Optional<User> authenticated = userService.authenticate(
                validUser.getEmail(),
                "senha@123"  // diferente de Senha@123
        );

        assertFalse(authenticated.isPresent(), "Senha deve ser case-sensitive");
    }

    @Test
    @DisplayName("TC024 - Login com email nulo")
    void tc024_shouldFailWhenEmailIsNull() {
        Optional<User> authenticated = userService.authenticate(null, "123456");

        assertFalse(authenticated.isPresent());
    }

    @Test
    @DisplayName("TC025 - Login com senha nula")
    void tc025_shouldFailWhenPasswordIsNull() {
        userService.createUser(validUser);

        Optional<User> authenticated = userService.authenticate(validUser.getEmail(), null);

        assertFalse(authenticated.isPresent());
    }

    @Test
    @DisplayName("TC026 - Múltiplos logins com mesma conta (deve permitir)")
    void tc026_shouldAllowMultipleLoginsWithSameCredentials() {
        userService.createUser(validUser);

        Optional<User> login1 = userService.authenticate(validUser.getEmail(), validUser.getPassword());
        Optional<User> login2 = userService.authenticate(validUser.getEmail(), validUser.getPassword());

        assertTrue(login1.isPresent());
        assertTrue(login2.isPresent());
        assertEquals(login1.get().getId(), login2.get().getId());
    }

    @Test
    @DisplayName("TC027 - Login após alteração de senha (falha com senha antiga)")
    void tc027_shouldFailLoginAfterPasswordChangeWithOldPassword() {
        User saved = userService.createUser(validUser);

        // Simula mudança de senha
        saved.setPassword("NovaSenha@456");
        userRepository.save(saved);  // atualiza

        Optional<User> authenticated = userService.authenticate(
                validUser.getEmail(),
                "Senha@123"  // senha antiga
        );

        assertFalse(authenticated.isPresent(), "Não deve logar com senha antiga após alteração");
    }

    @Test
    @DisplayName("TC028 - Login com email contendo espaços extras (falha)")
    void tc028_shouldFailLoginWhenEmailHasExtraSpaces() {
        userService.createUser(validUser);

        Optional<User> authenticated = userService.authenticate(
                "  " + validUser.getEmail() + "  ",
                validUser.getPassword()
        );

        assertFalse(authenticated.isPresent(), "Email com espaços extras não deve autenticar");
    }
}