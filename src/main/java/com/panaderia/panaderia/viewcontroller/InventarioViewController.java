package com.panaderia.panaderia.viewcontroller;

import com.panaderia.panaderia.model.Inventario;
import com.panaderia.panaderia.model.Producto;
import com.panaderia.panaderia.model.Usuario;
import com.panaderia.panaderia.repository.InventarioRepository;
import com.panaderia.panaderia.repository.ProductoRepository;
import com.panaderia.panaderia.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/vista/inventario")
public class InventarioViewController {

    private final InventarioRepository inventarioRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public InventarioViewController(
            InventarioRepository inventarioRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository
    ) {
        this.inventarioRepository = inventarioRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

  
    @GetMapping
    public String mostrarInventario(Model model, HttpSession session,
                                    @RequestParam(value = "error", required = false) String error) {

        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (usuario == null) {
            return "redirect:/usuarios/login";
        }

        List<Inventario> listaInventario = inventarioRepository.findAllByActivoTrue();
        List<Producto> listaProductos = productoRepository.findAll();
        List<Usuario> listaUsuarios = usuarioRepository.findAll();

        String tipoUsuarioActual = usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase();

        model.addAttribute("listaInventario", listaInventario);
        model.addAttribute("listaProductos", listaProductos);
        model.addAttribute("listaUsuarios", listaUsuarios);
        model.addAttribute("nuevoInventario", new Inventario());
        model.addAttribute("nuevoProducto", "");
        model.addAttribute("tipoUsuarioActual", tipoUsuarioActual);
        model.addAttribute("error", error);

        return "inventario";
    }

    
    @PostMapping("/agregar")
    public String agregarInventario(
            @ModelAttribute Inventario nuevoInventario,
            @RequestParam(value = "productoSeleccionado", required = false) Integer idProducto,
            @RequestParam(value = "nuevoProducto", required = false) String nuevoProductoNombre,
            @RequestParam("usuario.idUsuario") Integer idUsuario,
            HttpSession session
    ) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (!tienePermiso(usuario, "GERENTE", "COORDINADOR")) {
            return "redirect:/vista/inventario?error=Sin permisos para agregar inventario";
        }

        Producto producto = obtenerProducto(idProducto, nuevoProductoNombre);

        Usuario usuarioSeleccionado = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("ID de usuario no válido: " + idUsuario));

        nuevoInventario.setProducto(producto);
        nuevoInventario.setUsuario(usuarioSeleccionado);
        nuevoInventario.setActivo(true);

        inventarioRepository.save(nuevoInventario);

        return "redirect:/vista/inventario";
    }

  
    @GetMapping("/editar/{id}")
    public String editarInventario(@PathVariable Integer id, Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (!tienePermiso(usuario, "GERENTE", "COORDINADOR")) {
            return "redirect:/vista/inventario?error=Sin permisos para editar inventario";
        }

        Inventario inventario = inventarioRepository.findByIdRegistroAndActivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventario no encontrado o inactivo"));

        model.addAttribute("inventario", inventario);
        model.addAttribute("listaProductos", productoRepository.findAll());
        model.addAttribute("listaUsuarios", usuarioRepository.findAll());
        model.addAttribute("nuevoProducto", "");
        model.addAttribute("tipoUsuarioActual", usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase());

        return "editar_inventario";
    }

    
    @PostMapping("/actualizar")
    public String actualizarInventario(
            @ModelAttribute Inventario inventario,
            @RequestParam(value = "productoSeleccionado", required = false) Integer idProducto,
            @RequestParam(value = "nuevoProducto", required = false) String nuevoProductoNombre,
            @RequestParam("usuario.idUsuario") Integer idUsuario,
            HttpSession session
    ) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (!tienePermiso(usuario, "GERENTE", "COORDINADOR")) {
            return "redirect:/vista/inventario?error=Sin permisos para actualizar inventario";
        }

        Producto producto = obtenerProducto(idProducto, nuevoProductoNombre);

        Usuario usuarioSeleccionado = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new IllegalArgumentException("ID de usuario no válido: " + idUsuario));

        Inventario inventarioExistente = inventarioRepository.findByIdRegistroAndActivoTrue(inventario.getIdRegistro())
                .orElseThrow(() -> new IllegalArgumentException("Inventario no encontrado o inactivo"));

        inventario.setProducto(producto);
        inventario.setUsuario(usuarioSeleccionado);
        inventario.setActivo(inventarioExistente.isActivo());

        inventarioRepository.save(inventario);

        return "redirect:/vista/inventario";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminarInventario(@PathVariable Integer id, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuario");
        if (!tienePermiso(usuario, "GERENTE", "COORDINADOR")) {
            return "redirect:/vista/inventario?error=Sin permisos para eliminar inventario";
        }

        Inventario inventario = inventarioRepository.findByIdRegistroAndActivoTrue(id)
                .orElseThrow(() -> new IllegalArgumentException("Inventario no encontrado o inactivo"));

        inventario.setActivo(false);
        inventarioRepository.save(inventario);

        return "redirect:/vista/inventario";
    }

    
    private boolean tienePermiso(Usuario usuario, String... rolesPermitidos) {
        if (usuario == null || usuario.getTipoUsuario() == null) return false;
        String rol = usuario.getTipoUsuario().getNombreTipoUsuario().toUpperCase();
        for (String r : rolesPermitidos) {
            if (rol.equals(r.toUpperCase())) return true;
        }
        return false;
    }

    private Producto obtenerProducto(Integer idProducto, String nuevoProductoNombre) {
        if (nuevoProductoNombre != null && !nuevoProductoNombre.trim().isEmpty()) {
            Producto producto = new Producto();
            producto.setNombre(nuevoProductoNombre.trim());
            producto.setActivo(true);
            productoRepository.save(producto);
            return producto;
        } else if (idProducto != null) {
            return productoRepository.findById(idProducto)
                    .orElseThrow(() -> new IllegalArgumentException("ID de producto no válido: " + idProducto));
        } else {
            throw new IllegalArgumentException("Debe seleccionar un producto o escribir uno nuevo.");
        }
    }
}