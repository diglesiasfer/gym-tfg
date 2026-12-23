package ies.tetuan.gymbackend.controller;


import ies.tetuan.gymbackend.entity.PublicacionSocial;
import ies.tetuan.gymbackend.repository.PublicacionSocialRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/social")
public class PublicacionSocialController {

    @Autowired
    private PublicacionSocialRepository publicacionRepository;

    // GET: Cargar el muro (Feed)
    @GetMapping
    public List<PublicacionSocial> obtenerMuro() {
        return publicacionRepository.findAll();
    }

    // POST: Subir una nueva publicación
    @PostMapping
    public PublicacionSocial crearPublicacion(@RequestBody PublicacionSocial publicacion) {
        return publicacionRepository.save(publicacion);
    }

    // PUT: Darle "Like" a una foto (Buscamos por ID, sumamos 1 y guardamos)
    @PutMapping("/{id}/like")
    public PublicacionSocial darLike(@PathVariable Long id) {
        Optional<PublicacionSocial> publicacionOpt = publicacionRepository.findById(id);
        if (publicacionOpt.isPresent()) {
            PublicacionSocial pub = publicacionOpt.get();
            pub.setLikesCount(pub.getLikesCount() + 1);
            return publicacionRepository.save(pub);
        }
        return null; // En un proyecto real aquí devolveríamos un error 404
    }
    // 👇 AÑADIMOS EL REPOSITORIO DE USUARIOS (Ponlo arriba con los otros @Autowired si no lo tienes)
    @Autowired
    private ies.tetuan.gymbackend.repository.UsuarioRepository usuarioRepo;
    @Autowired
    private ies.tetuan.gymbackend.service.FileStorageService fileStorage;
    @PostMapping("/publicar")
    public org.springframework.http.ResponseEntity<?> crearPublicacion(
            @RequestParam("texto") String texto,
            @RequestParam(value = "foto", required = false) org.springframework.web.multipart.MultipartFile foto,
            org.springframework.security.core.Authentication auth) throws java.io.IOException {

        ies.tetuan.gymbackend.entity.Usuario yo = usuarioRepo.findByEmail(auth.getName()).orElseThrow();
        ies.tetuan.gymbackend.entity.PublicacionSocial post = new ies.tetuan.gymbackend.entity.PublicacionSocial();
        post.setUsuario(yo);
        post.setTextoCaption(texto);
        post.setFechaPublicacion(java.time.LocalDateTime.now());
        post.setLikesCount(0);

        if (foto != null && !foto.isEmpty()) {
            post.setUrlImagen(fileStorage.guardarFotoMuro(foto));
        }

        publicacionRepository.save(post);
        return org.springframework.http.ResponseEntity.ok(post);
    }
}
