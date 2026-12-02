package sg;

import britva.client.render.ColorUtils;

public record SilkMaterial(int baseColor, float speed, float scale, float noise, float rotation, float time) implements sg.ShaderQuadMaterial {
   @Override
   public String fragmentSource() {
      return "#version 330 core\n\nin vec2 texCoord;\nin vec4 vColor;\n\nout vec4 fragColor;\n\nuniform vec4 silkPack;\nuniform vec4 colorPack;\n\nfloat noise(vec2 coord) {\n    float e = 2.718281828459045;\n    vec2 r = e * sin(e * coord);\n    return fract(r.x * r.y * (1.0 + coord.x));\n}\n\nvec2 rotate(vec2 uv, float angle) {\n    float c = cos(angle);\n    float s = sin(angle);\n    mat2 rot = mat2(c, -s, s, c);\n    return rot * uv;\n}\n\nfloat displaceA(float coord, float phase) {\n    float result = sin(coord * 2.123 + phase) * 0.20;\n    result += sin(coord * 3.234 + phase * 2.0) * 0.10;\n    result += sin(coord * 0.589 - phase) * 0.50;\n    return result;\n}\n\nfloat displaceB(float coord, float phase) {\n    float result = sin(coord * 1.345 - phase) * 0.30;\n    result += sin(coord * 2.734 + phase * 2.0) * 0.20;\n    result += sin(coord * 0.189 + phase) * 0.30;\n    return result;\n}\n\nvec2 warp(vec2 coord, float phase, float power) {\n    float warpAx = coord.x + displaceA(coord.y + cos(phase) * 0.35, phase) * power;\n    float warpAy = coord.y - displaceA(coord.x + sin(phase) * 0.35, phase) * power;\n    float warpBx = coord.x + displaceB(coord.y - sin(phase) * 0.35, phase) * power;\n    float warpBy = coord.y - displaceB(coord.x - cos(phase) * 0.35, phase) * power;\n    vec2 fieldA = vec2(warpAx, warpAy);\n    vec2 fieldB = vec2(warpBx, warpBy);\n    float blend = 0.5 + 0.5 * sin(phase);\n    return mix(fieldA, fieldB, blend);\n}\n\nvoid main() {\n    float rnd = noise(gl_FragCoord.xy);\n    float phase = colorPack.w;\n    float power = 0.34;\n    vec2 coord = texCoord * 2.0 - 1.0;\n    coord = rotate(coord, silkPack.w);\n    coord = warp(coord, phase, power);\n    vec2 uv = coord * 0.5 + 0.5;\n    uv = rotate(uv * silkPack.y, silkPack.w);\n    vec2 tex = uv * silkPack.y;\n\n    tex.x += 0.06 * sin(phase) + 0.02 * cos(phase * 2.0);\n    tex.y += 0.06 * cos(phase) + 0.03 * sin(8.0 * tex.x - phase);\n\n    float wave = tex.x + tex.y + cos(3.0 * tex.x + 5.0 * tex.y + phase);\n    float silk = tex.x + tex.y + sin(phase) * 0.35;\n    float pattern = 0.6 + 0.4 * sin(5.0 * wave + sin(20.0 * silk));\n    float light = smoothstep(0.28, 1.0, pattern);\n    float flow = smoothstep(0.48, 0.96, pattern);\n    vec3 back = vColor.rgb;\n    vec3 line = colorPack.rgb;\n    vec3 grain = vec3((rnd - 0.5) / 18.0 * silkPack.z);\n    vec3 color = mix(back, line, light * 0.82 + flow * 0.18) + grain;\n\n    fragColor = vec4(clamp(color, 0.0, 1.0), vColor.a);\n}\n";
   }

   @Override
   public String vertexSource() {
      return "#version 330 core\n\nlayout (location = 0) in vec3 aPos;\nlayout (location = 1) in vec2 aTexCoord;\nlayout (location = 2) in vec4 aColor;\n\nout vec2 texCoord;\nout vec4 vColor;\n\nvoid main() {\n    gl_Position = vec4(aPos, 1.0);\n    texCoord = aTexCoord;\n    vColor = aColor;\n}\n";
   }

   @Override
   public void uploadUniforms(sg.GlShaderProgram shaderProgram, int vertexColor, float width, float height) {
      shaderProgram.setFloat4("silkPack", this.speed, this.scale, this.noise, this.rotation);
      shaderProgram.setFloat4(
         "colorPack", ColorUtils.red(this.baseColor) / 255.0F, ColorUtils.green(this.baseColor) / 255.0F, ColorUtils.blue(this.baseColor) / 255.0F, this.time
      );
   }
}
