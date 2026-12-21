package com.example.catalog.actions;

import com.example.catalog.model.Category;
import com.example.catalog.service.CategoryInUseException;
import com.example.catalog.service.CategoryService;
import com.example.catalog.service.CategoryStat;
import com.example.catalog.service.ProductService;
import com.example.catalog.web.CatalogActionSupport;
import org.apache.struts2.Preparable;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.InterceptorRef;
import org.apache.struts2.convention.annotation.Namespace;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.convention.annotation.Results;
import org.apache.struts2.interceptor.httpmethod.HttpPost;
import org.apache.struts2.interceptor.parameter.StrutsParameter;
import org.apache.struts2.interceptor.validation.SkipValidation;
import org.apache.struts2.validator.annotations.RequiredStringValidator;
import org.apache.struts2.validator.annotations.StringLengthFieldValidator;
import org.apache.struts2.validator.annotations.Validations;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Category management, configured with the <b>Convention plugin</b> instead of {@code struts.xml}: the class
 * lives in a package named {@code actions}, ends in {@code Action}, and its methods are mapped with
 * {@link Action} annotations. Dispatcher results are found under {@code /WEB-INF/content/}.
 *
 * <p>Validation is declared with <b>annotations</b> ({@link Validations}) on {@link #save()}; the other methods
 * are marked {@link SkipValidation}.
 */
@Namespace("/")
@Results(@Result(name = "input", location = "categories.jsp"))
public class CategoriesAction extends CatalogActionSupport implements Preparable {

    private Long id;
    private String name;
    private String description;

    private List<Category> categories;
    private Map<Long, CategoryStat> stats;

    public CategoriesAction() {
    }

    CategoriesAction(ProductService productService, CategoryService categoryService) {
        super(productService, categoryService);
    }

    @Override
    public void prepare() {
        categories = categoryService().findAll();
        stats = productService().statsByCategory().stream()
                .collect(Collectors.toMap(CategoryStat::getCategoryId, Function.identity()));
    }

    /** {@code GET /categories}: the list and the "new category" form ({@code categories.jsp}). */
    @Override
    @SkipValidation
    @Action("categories")
    public String execute() {
        return SUCCESS;
    }

    /** {@code POST /categories-save}: CSRF token, annotation validation, then redirect with a flash message. */
    @HttpPost
    @Action(value = "categories-save",
            interceptorRefs = @InterceptorRef("catalogSecureStack"),
            results = @Result(type = "redirectAction", params = {"actionName", "categories"}))
    @Validations(
            requiredStrings = @RequiredStringValidator(fieldName = "name", key = "category.name.required"),
            stringLengthFields = {
                    @StringLengthFieldValidator(fieldName = "name", maxLength = "60",
                            key = "category.name.length"),
                    @StringLengthFieldValidator(fieldName = "description", maxLength = "255",
                            key = "category.description.length")
            })
    public String save() {
        if (categoryService().nameTaken(name)) {
            addFieldError("name", getText("category.name.taken", new String[] {name.trim()}));
            return INPUT;
        }
        Category created = categoryService().create(name, description);
        addActionMessage(getText("category.created", new String[] {created.getName()}));
        return SUCCESS;
    }

    /** {@code POST /categories-delete}: refuses to delete a category that still has products. */
    @HttpPost
    @SkipValidation
    @Action(value = "categories-delete",
            interceptorRefs = @InterceptorRef("catalogSecureStack"),
            results = @Result(type = "redirectAction", params = {"actionName", "categories"}))
    public String delete() {
        try {
            String deleted = categoryService().delete(id);
            addActionMessage(getText("category.deleted", new String[] {deleted}));
        } catch (CategoryInUseException e) {
            addActionError(getText("category.inUse", new String[] {String.valueOf(e.getProductCount())}));
        }
        return SUCCESS;
    }

    /** @return the product count of a category (0 if it has none) */
    public long productCount(Long categoryId) {
        CategoryStat stat = stats.get(categoryId);
        return stat == null ? 0 : stat.getProducts();
    }

    public Long getId() {
        return id;
    }

    @StrutsParameter
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    @StrutsParameter
    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    @StrutsParameter
    public void setDescription(String description) {
        this.description = description;
    }

    public List<Category> getCategories() {
        return categories;
    }
}
