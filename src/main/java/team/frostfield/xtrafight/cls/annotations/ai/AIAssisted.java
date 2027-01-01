package team.frostfield.xtrafight.cls.annotations.ai;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Marked for methods, fields, classes, and anything that was assisted by AI, to clarify which code was human-written in this API.
 * <P>
 * <B>IF PRESENT</B>, note that the used code having this annotation is not safe to use!
 * </P>
 * @see AIGenerated
 */
@Retention(RetentionPolicy.SOURCE)
public @interface AIAssisted {
    AiType value() default AiType.NONE;
}
