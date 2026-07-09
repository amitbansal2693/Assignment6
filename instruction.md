Practical Task A — Thymeleaf UI Wiring

Starting point: the pre-prepared Spring Boot app.
Required tasks:
1.	Uncomment spring-boot-starter-thymeleaf in pom.xml.
2.	Create AnimalPageController (separate from the REST controller).
3.	GET /— home page with links to the list and the form.
4.	GET /animals — list page: shows all animals with photo, name, type, breed, age, description.
5.	GET /animals/new — form page with bound AnimalForm object.
6.	POST /animals — call service, redirect to /animals.
7.	Add a <nav> with Home / All animals / Add animal links on all three pages.
8.	Images at consistent size: width="300" height="200" style="object-fit: cover;".
      Success criteria:
      •	Navigating to / shows the home page with working navigation links.
      •	/animals shows the live list with animal photos at consistent size.
      •	Clicking "Add animal" opens the form; submitting it adds the animal and returns to the list.
      •	All three pages share the same navigation.
      •	The form is usable by keyboard navigation.
      Bonus:
      •	Display a validation message for a blank name.
      •	Add a link from the list page to Swagger UI.
      •	Replace the default Spring Security login page with your own.

Practical Task Brief A - Add Thymeleaf: Three Pages With Navigation (1/2)
Starting point: the pre-prepared Spring Boot app 	Step 4 — Animal list page
+ static/animals.html. • GET/animal adds animalService.findAll() to Model as "ani Step 1 — Enable Thymeleaf mals", returns "animals".
  •	In pom.xml uncomment the spring-boot-starter- • Move static/animals.html to templates/animals.html. thymeleaf dependency. • Add xmlns:th="http://www.thymeleaf.org" to <html>.
  Step 2 — Create AnimalPageController	• Replace the three hard-coded <li> blocks with
  •	New class in controller/ with @Controller and 	one th:each loop.
  @RequiredArgsConstructor	• Use th:text for each text field, th:src + th:alt on <img>.
  •	Inject AnimalService.	• Keep width="300" height="200" style="object-fit: cover;" as
  Step 3 — Home page	plain HTML.
  •	GET / returns "index".	• Add the <nav> at the top.
  •	Create templates/index.html:
  –	Heading: "Welcome to the Shelter".
  –	Short description.
  –	Link to /animals and a <nav> (Home | All animals | Add animal).
  Practical Task Brief A - Add Thymeleaf: Three Pages With Navigation (2/2)
  Step 5 — Add-animal form page	Expected outcome:
  •	GET /animals/new puts new
  AnimalForm(null,null,null,null,null,null) in model as "form", , adds `AnimalType.values()` to the model as `"types"`, returns "animals-new".
  •	Create templates/animals-new.html:
  –	Same <nav>.
  –	<form th:action="@{/animals}" th:object="${form}" method="post">.	•	/ loads with welcome text and working navigation.
  •	/animals shows all animals with photos at consistent size.
  •	Clicking "Add animal" opens the form; submitting adds the animal and returns to the list.
  •	All three pages share the same navigation bar.
  •	The form is usable by keyboard navigation.
  –	Each input uses th:field="*{fieldName}" and has an accessible <label>.
  –	Submit button: "Add animal". Link: "Back to list".
  Step 6 — Form submit
  • POST /animals calls animalService.create(form), returns "redirect:/animals".
  Task A Bonus tasks — Thymeleaf (1/2)
  Bonus A — Animal detail page	Bonus D — Conditional CSS class based on status
  •	GET /animals/{id} fetches the animal by id; return 404 	•	In animals.html add a <span> next to each animal name.
  (ResponseStatusException) if absent, otherwise pass it 	•	Use th:classappend="${a.status.name() == 'ADOPTED'} ? 'badgeto "animal" template.	adopted' : 'badge-available'".
  •	Create templates/animal.html showing all fields and the photo.	•	Add CSS for .badge-adopted (grey/muted) and .badge-
  •	On the list page wrap each animal name in a link: <a 	available (green) in a <style> block.
  th:href="@{/animals/{id}(id=${a.id})}">…</a>.
  Bonus E — Shared nav fragment
  Bonus B — Validation errors on the form	•	Create templates/fragments/nav.html containing <nav
  •	Add @Valid to @ModelAttribute AnimalForm form in POST /animals.	th:fragment="nav">…</nav> with the same links.
  •	Add BindingResult result immediately after — • In all three page templates replace the inline <nav> block with <div if result.hasErrors() return "animals-new" instead of redirecting. th:replace="~{fragments/nav :: nav}">.
  •	Below each input add <span th:errors="*{fieldName}" 	•	Confirm all pages still render the navigation after the change. class="error"> to show the message.
  Bonus C — Flash message after successful add (PRG pattern)
  •	Add RedirectAttributes redirectAttrs to POST /animals.
  •	After save call redirectAttrs.addFlashAttribute("message", "Animal added!") before redirecting.
  •	In animals.html add <p th:if="${message}" th:text="${message}" role="status"> at the top of <main>.
  •	Look up the Post-Redirect-Get (PRG) pattern and explain why it matters.
  Task A Bonus tasks — Thymeleaf (2/2)
  Bonus F — Filter animals by type	Bonus H — Custom login page
  •	Add optional @RequestParam(required = false) AnimalType • type to GET /animals.
  •	Update AnimalService.findAll() to accept and apply an AnimalType filter when non-null.
  •	In animals.html add filter links: <a • th:href="@{/animals(type='CAT')}">Cats</a>, Dogs,
  Other, All.
  •
  Bonus G — Populate type dropdown via JavaScript fetch
  •	Add GET /api/animaltypes to AnimalApiController returning List.of(AnimalTyp
  e.values()).	•
  •	In animals-new.html remove the hard-coded <option> tags and add a <script> block that calls fetch('/api/animaltypes'), iterates the JSON array, and
  appends <option> elements to the <select>.	•	Add .formLogin(form ->
  form.loginPage("/login").defaultSuccessUrl("/animals"
  , true)) to SecurityConfig, and permitAll() the /login route.
  Add GET
  /login to AnimalPageController returning "login".
  Create templates/login.html with a <form th:action="@{/login}" method="post"> containing username and password fields (exact names) and a submit button.
  Make it visibly your own: different heading/copy, your own layout or styling — not a copy of the default Spring Security login page.
  If the URL has ?error, show a visible "Invalid username or password" message (th:if="${param.error}").
  • Compare with Step 5: which approach is simpler? Which is more decoupled from the server template?
