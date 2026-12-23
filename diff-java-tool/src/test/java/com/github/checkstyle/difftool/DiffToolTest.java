///////////////////////////////////////////////////////////////////////////////////////////////
// checkstyle: Checks Java source code and other text files for adherence to a set of rules.
// Copyright (C) 2001-2026 the original author or authors.
//
// This library is free software; you can redistribute it and/or
// modify it under the terms of the GNU Lesser General Public
// License as published by the Free Software Foundation; either
// version 2.1 of the License, or (at your option) any later version.
//
// This library is distributed in the hope that it will be useful,
// but WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// Lesser General Public License for more details.
//
// You should have received a copy of the GNU Lesser General Public
// License along with this library; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
///////////////////////////////////////////////////////////////////////////////////////////////

package com.github.checkstyle.difftool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermission;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

import org.apache.commons.cli.CommandLine;
import org.eclipse.jgit.api.Git;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledOnOs;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test class for DiffTool.
 */
class DiffToolTest {

    /**
     * Tests isValidCheckstyleConfigsCombination with all configs null.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testIsValidCheckstyleConfigsCombinationAllConfigsNull() throws Exception {
        final Method method = getDeclaredMethod("isValidCheckstyleConfigsCombination",
                String.class, String.class, String.class, String.class);
        final boolean result = (boolean) method.invoke(null, null, null, null, "diff");
        assertFalse(result, "Expected false when all configs are null");
    }

    /**
     * Tests isValidCheckstyleConfigsCombination with config not null.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testIsValidCheckstyleConfigsCombinationConfigNotNull() throws Exception {
        final Method method = getDeclaredMethod("isValidCheckstyleConfigsCombination",
                String.class, String.class, String.class, String.class);
        final boolean result = (boolean) method.invoke(null, "config.xml", null, null, "diff");
        assertTrue(result, "Expected true when config is not null");
    }

    /**
     * Tests isValidCheckstyleConfigsCombination with config and base config not null.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testIsValidCheckstyleConfigsCombinationConfigAndBaseConfigNotNull() throws Exception {
        final Method method = getDeclaredMethod("isValidCheckstyleConfigsCombination",
                String.class, String.class, String.class, String.class);
        final boolean result = (boolean) method.invoke(null, "config.xml",
                "baseConfig.xml", null, "diff");
        assertFalse(result, "Expected false when config and base config are not null");
    }

    /**
     * Tests isValidCheckstyleConfigsCombination with base and patch config not null in diff mode.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testIsValidCheckstyleConfigsCombinationBaseAndPatchConfigNotNullDiffMode()
            throws Exception {
        final Method method = getDeclaredMethod("isValidCheckstyleConfigsCombination",
                String.class, String.class, String.class, String.class);
        final boolean result = (boolean) method.invoke(null,
                null,
                "baseConfig.xml",
                "patchConfig.xml",
                "diff");
        assertTrue(result,
                "Expected true when base and patch config are not null in diff mode");
    }

    /**
     * Tests isValidCheckstyleConfigsCombination with base config null
     * and patch config not null in diff mode.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testIsValidCheckstyleConfigsCombinationBaseConfigNullPatchConfigNotNullDiffMode()
            throws Exception {
        final Method method = getDeclaredMethod("isValidCheckstyleConfigsCombination",
                String.class, String.class, String.class, String.class);
        final boolean result = (boolean) method.invoke(
            null, null, null, "patchConfig.xml", "diff");
        assertFalse(result,
                "Expected false when base config is null "
                        + "and patch config is not null in diff mode");
    }

    /**
     * Tests isValidCheckstyleConfigsCombination with base config not null
     * and patch config null in diff mode.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testIsValidCheckstyleConfigsCombinationBaseConfigNotNullPatchConfigNullDiffMode()
            throws Exception {
        final Method method = getDeclaredMethod("isValidCheckstyleConfigsCombination",
                String.class, String.class, String.class, String.class);
        final boolean result = (boolean) method.invoke(null, null,
                "baseConfig.xml", null, "diff");
        assertFalse(
                result,
                "Expected false when base config is not null and patch config is null "
                         + "in diff mode"
        );
    }

    /**
     * Tests isValidCheckstyleConfigsCombination in single mode with config.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testIsValidCheckstyleConfigsCombinationSingleModeWithConfig() throws Exception {
        final Method method = getDeclaredMethod("isValidCheckstyleConfigsCombination",
                String.class, String.class, String.class, String.class);
        final boolean result = (boolean) method.invoke(null, "config.xml", null, null, "single");
        assertFalse(result, "Expected false in single mode with config");
    }

    /**
     * Tests isValidCheckstyleConfigsCombination in single mode with patch config.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testIsValidCheckstyleConfigsCombinationSingleModeWithPatchConfig() throws Exception {
        final Method method = getDeclaredMethod("isValidCheckstyleConfigsCombination",
                String.class, String.class, String.class, String.class);
        final boolean result = (
                boolean) method.invoke(null, null, null, "patchConfig.xml", "single");
        assertTrue(result, "Expected true in single mode with patch config");
    }

    /**
     * Tests Config constructor with valid input.
     *
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testConfigConstructorValidInput() throws Exception {
        final String[] args = {
            "-r", "/path/to/repo",
            "-p", "patchBranch",
            "-l", "projects.txt",
            "-m", "diff",
            "-bc", "baseConfig.xml",
            "-pc", "patchConfig.xml",
        };
        final CommandLine cmd = DiffTool.getCliOptions(args);

        final Class<?> configClass =
                Class.forName("com.github.checkstyle.difftool.DiffTool$Config");
        final java.lang.reflect.Constructor<?> constructor =
                configClass.getDeclaredConstructor(CommandLine.class);
        constructor.setAccessible(true);
        final Object configInstance = constructor.newInstance(cmd);

        final Method getModeMethod = configClass.getMethod("getMode");
        final String mode = (String) getModeMethod.invoke(configInstance);
        assertEquals("diff", mode, "Mode should be 'diff'");
    }

    /**
     * Tests that postProcessCheckstyleReport rewrites the local absolute source path
     * prefix to the repository path while streaming the report line by line, leaving
     * unrelated lines untouched.
     *
     * @param tempDir a temporary directory for the report, provided by JUnit
     * @throws Exception if an error occurs during the test
     */
    @Test
    void testPostProcessCheckstyleReportRewritesPaths(@TempDir final Path tempDir)
            throws Exception {
        final String repoName = "mockRepo";
        final String repoPath = "/repos/mockRepo";
        final String localPathPrefix = new File(
                "src" + File.separator + "main" + File.separator + "java"
                        + File.separator + repoName).getAbsolutePath();

        final Path reportPath = tempDir.resolve("checkstyle-result.xml");
        final List<String> originalLines = List.of(
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>",
                "<checkstyle version=\"10.17.0\">",
                "<file name=\"" + localPathPrefix + File.separator + "Foo.java\">",
                "<error line=\"1\" message=\"unrelated\"/>",
                "</file>",
                "<file name=\"" + localPathPrefix + File.separator + "Bar.java\">",
                "</file>",
                "</checkstyle>");
        Files.write(reportPath, originalLines, StandardCharsets.UTF_8);

        final Method method = getDeclaredMethod("postProcessCheckstyleReport",
                String.class, String.class, String.class);
        method.invoke(null, tempDir.toString(), repoName, repoPath);

        final String result = Files.readString(reportPath, StandardCharsets.UTF_8);
        assertFalse(result.contains(localPathPrefix),
                "Local absolute path prefix should have been replaced");
        assertTrue(result.contains(repoPath + File.separator + "Foo.java"),
                "Path should have been rewritten to the repository path");
        assertTrue(result.contains("message=\"unrelated\""),
                "Unrelated content should be preserved");
    }

    /**
     * Tests end-to-end refFiles resolution via the public DiffTool CLI entry point for
     * YAML input in diff mode with --shortFilePaths, covering local spaces/&amp; directories
     * and cloned repositories.
     *
     * @param tempDir temporary directory for isolated test artifacts
     * @throws Exception if setup or subprocess execution fails
     */
    @Test
    @DisabledOnOs(value = OS.WINDOWS,
            disabledReason = "DiffTool invokes ./mvnw using POSIX shell syntax")
    void testMainPassesRefFilesForYamlDiffMode(@TempDir final Path tempDir) throws Exception {
        final Path workDir = tempDir.resolve("run-yaml");
        Files.createDirectories(workDir);
        final Path fakeBin = createFakeMavenBin(tempDir.resolve("bin-yaml"));
        final Path checkstyleRepo = createFakeCheckstyleRepo(tempDir.resolve("cs-yaml"));
        final Path stubJar = createStubDiffToolJar(tempDir.resolve("stub-yaml"));
        final Path baseCfg = tempDir.resolve("base.xml");
        final Path patchCfg = tempDir.resolve("patch.xml");
        Files.writeString(baseCfg, "<module name=\"Checker\"/>\n", StandardCharsets.UTF_8);
        Files.writeString(patchCfg, "<module name=\"Checker\"/>\n", StandardCharsets.UTF_8);

        final Path localDir = tempDir.resolve("local proj & demo");
        Files.createDirectories(localDir);
        final Path remoteRepo = createLocalGitProject(tempDir.resolve("remote-yaml-src"));

        final Path yamlFile = tempDir.resolve("projects.yml");
        Files.writeString(yamlFile,
                "projects:\n"
                        + "  - name: local-proj\n"
                        + "    scm: local\n"
                        + "    url: " + localDir + "\n"
                        + "  - name: remote-proj\n"
                        + "    scm: git\n"
                        + "    url: " + remoteRepo.toUri() + "\n"
                        + "    reference: main\n",
                StandardCharsets.UTF_8);

        final int exitCode = runDiffToolSubprocess(workDir, fakeBin,
                "-r", checkstyleRepo.toString(),
                "-p", "patch",
                "-b", "master",
                "-l", yamlFile.toString(),
                "-m", "diff",
                "-bc", baseCfg.toString(),
                "-pc", patchCfg.toString(),
                "-s",
                "-dt", stubJar.toString());
        assertEquals(0, exitCode, "DiffTool.main should exit 0 for valid YAML diff run");

        final List<String> localArgs = readStubArgs(workDir, "local-proj");
        assertTrue(localArgs.contains("--baseReport"), "Diff mode should include --baseReport");
        assertTrue(localArgs.contains("--shortFilePaths"),
                "Expected --shortFilePaths when -s flag is set");
        assertEquals(localDir.toString(), argValueAfter(localArgs, "--refFiles"),
                "Local YAML project should pass its exact space/& path via --refFiles");

        final List<String> remoteArgs = readStubArgs(workDir, "remote-proj");
        final Path expectedCloneDir = workDir.resolve("repositories").resolve("remote-proj");
        assertEquals(expectedCloneDir.toAbsolutePath().toString(),
                argValueAfter(remoteArgs, "--refFiles"),
                "Cloned YAML project should pass repositories/<name> via --refFiles");
    }

    /**
     * Tests end-to-end refFiles resolution via the public DiffTool CLI entry point for
     * properties input in single mode without --shortFilePaths, covering local and cloned
     * repositories.
     *
     * @param tempDir temporary directory for isolated test artifacts
     * @throws Exception if setup or subprocess execution fails
     */
    @Test
    @DisabledOnOs(value = OS.WINDOWS,
            disabledReason = "DiffTool invokes ./mvnw using POSIX shell syntax")
    void testMainPassesRefFilesForPropertiesSingleMode(@TempDir final Path tempDir)
            throws Exception {
        final Path workDir = tempDir.resolve("run-props");
        Files.createDirectories(workDir);
        final Path fakeBin = createFakeMavenBin(tempDir.resolve("bin-props"));
        final Path checkstyleRepo = createFakeCheckstyleRepo(tempDir.resolve("cs-props"));
        final Path stubJar = createStubDiffToolJar(tempDir.resolve("stub-props"));
        final Path patchCfg = tempDir.resolve("patch-single.xml");
        Files.writeString(patchCfg, "<module name=\"Checker\"/>\n", StandardCharsets.UTF_8);

        final Path localDir = tempDir.resolve("prop local dir");
        Files.createDirectories(localDir);
        final Path remoteRepo = createLocalGitProject(tempDir.resolve("remote-prop-src"));

        final Path propsFile = tempDir.resolve("projects.properties");
        Files.writeString(propsFile,
                "# comment\n"
                        + "local-prop|local|" + localDir + "||\n"
                        + "remote-prop|git|" + remoteRepo.toUri() + "|main|\n",
                StandardCharsets.UTF_8);

        final int exitCode = runDiffToolSubprocess(workDir, fakeBin,
                "-r", checkstyleRepo.toString(),
                "-p", "patch",
                "-l", propsFile.toString(),
                "-m", "single",
                "-pc", patchCfg.toString(),
                "-dt", stubJar.toString());
        assertEquals(0, exitCode, "DiffTool.main should exit 0 for valid properties single run");

        final List<String> localArgs = readStubArgs(workDir, "local-prop");
        assertFalse(localArgs.contains("--baseReport"), "Single mode should omit --baseReport");
        assertFalse(localArgs.contains("--shortFilePaths"),
                "Single mode without -s should omit --shortFilePaths");
        assertEquals(localDir.toString(), argValueAfter(localArgs, "--refFiles"),
                "Local properties project should pass its directory via --refFiles");

        final List<String> remoteArgs = readStubArgs(workDir, "remote-prop");
        final Path expectedCloneDir = workDir.resolve("repositories").resolve("remote-prop");
        assertEquals(expectedCloneDir.toAbsolutePath().toString(),
                argValueAfter(remoteArgs, "--refFiles"),
                "Cloned properties project should pass repositories/<name> via --refFiles");
    }

    private int runDiffToolSubprocess(final Path workDir,
                                      final Path fakeBin,
                                      final String... cliArgs) throws Exception {
        final String javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        final List<String> cmd = new ArrayList<>();
        cmd.add(javaBin);
        cmd.add("-cp");
        cmd.add(System.getProperty("java.class.path"));
        cmd.add(DiffTool.class.getName());
        cmd.addAll(List.of(cliArgs));

        final ProcessBuilder processBuilder = new ProcessBuilder(cmd);
        processBuilder.directory(workDir.toFile());
        processBuilder.inheritIO();
        final Map<String, String> env = processBuilder.environment();
        String pathKey = "PATH";
        for (final String key : env.keySet()) {
            if ("PATH".equalsIgnoreCase(key)) {
                pathKey = key;
                break;
            }
        }
        final String existingPath = env.getOrDefault(pathKey, "");
        env.put(pathKey, fakeBin.toAbsolutePath() + File.pathSeparator + existingPath);

        final Process process = processBuilder.start();
        final boolean finished = process.waitFor(60, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new IllegalStateException("DiffTool subprocess timed out");
        }
        return process.exitValue();
    }

    private Path createFakeCheckstyleRepo(final Path repoDir) throws Exception {
        Files.createDirectories(repoDir);
        Files.writeString(repoDir.resolve("pom.xml"),
                "<project><version>10.17.0</version></project>\n",
                StandardCharsets.UTF_8);
        final Path mvnwUnix = repoDir.resolve("mvnw");
        Files.writeString(mvnwUnix, "#!/bin/sh\nexit 0\n", StandardCharsets.UTF_8);
        makeExecutableIfPosix(mvnwUnix);
        final Path mvnwWin = repoDir.resolve("mvnw.cmd");
        Files.writeString(mvnwWin, "@exit /b 0\r\n", StandardCharsets.UTF_8);

        try (Git git = Git.init().setDirectory(repoDir.toFile())
                .setInitialBranch("master").call()) {
            git.add().addFilepattern(".").call();
            git.commit().setSign(false).setMessage("init master").call();
            git.branchCreate().setName("patch").call();
        }
        return repoDir;
    }

    private Path createLocalGitProject(final Path repoDir) throws Exception {
        Files.createDirectories(repoDir);
        Files.writeString(repoDir.resolve("Sample.java"),
                "class Sample {}\n", StandardCharsets.UTF_8);
        try (Git git = Git.init().setDirectory(repoDir.toFile())
                .setInitialBranch("main").call()) {
            git.add().addFilepattern(".").call();
            git.commit().setSign(false).setMessage("init project").call();
        }
        return repoDir;
    }

    private Path createFakeMavenBin(final Path binDir) throws Exception {
        Files.createDirectories(binDir);
        final String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                + "<checkstyle version=\"10.17.0\"></checkstyle>";
        final Path mvnUnix = binDir.resolve("mvn");
        Files.writeString(mvnUnix,
                "#!/bin/sh\n"
                        + "for arg in \"$@\"; do\n"
                        + "  if [ \"$arg\" = \"site\" ]; then\n"
                        + "    mkdir -p target\n"
                        + "    printf '%s\\n' '" + xml + "' > target/checkstyle-result.xml\n"
                        + "  fi\n"
                        + "done\n"
                        + "exit 0\n",
                StandardCharsets.UTF_8);
        makeExecutableIfPosix(mvnUnix);

        final Path mvnWin = binDir.resolve("mvn.cmd");
        Files.writeString(mvnWin,
                "@echo off\r\n"
                        + "echo %* | findstr /C:\"site\" >nul\r\n"
                        + "if %errorlevel%==0 (\r\n"
                        + "  if not exist target mkdir target\r\n"
                        + "  echo ^<?xml version=\"1.0\" encoding=\"UTF-8\"?^>"
                        + "^<checkstyle version=\"10.17.0\"^>^</checkstyle^>"
                        + " > target\\checkstyle-result.xml\r\n"
                        + ")\r\n"
                        + "exit /b 0\r\n",
                StandardCharsets.UTF_8);
        return binDir;
    }

    private Path createStubDiffToolJar(final Path workDir) throws Exception {
        Files.createDirectories(workDir);
        final Path src = workDir.resolve("StubDiffTool.java");
        Files.writeString(src,
                "import java.nio.charset.StandardCharsets;\n"
                        + "import java.nio.file.Files;\n"
                        + "import java.nio.file.Path;\n"
                        + "import java.util.List;\n"
                        + "public final class StubDiffTool {\n"
                        + "  public static void main(String[] args) throws Exception {\n"
                        + "    String out = null;\n"
                        + "    for (int i = 0; i < args.length - 1; i++) {\n"
                        + "      if (\"--output\".equals(args[i])) { out = args[i + 1]; }\n"
                        + "    }\n"
                        + "    Path dir = Path.of(out);\n"
                        + "    Files.createDirectories(dir);\n"
                        + "    Files.write(dir.resolve(\"args.txt\"), List.of(args), "
                        + "StandardCharsets.UTF_8);\n"
                        + "    Files.writeString(dir.resolve(\"index.html\"), "
                        + "\"<html><body>total: 0</body></html>\", StandardCharsets.UTF_8);\n"
                        + "  }\n"
                        + "}\n",
                StandardCharsets.UTF_8);

        final Path txDir = workDir.resolve("com").resolve("github")
                .resolve("checkstyle").resolve("site");
        Files.createDirectories(txDir);
        final Path txSrc = txDir.resolve("TextTransform.java");
        Files.writeString(txSrc,
                "package com.github.checkstyle.site;\n"
                        + "import java.nio.file.Files;\n"
                        + "import java.nio.file.Path;\n"
                        + "import java.nio.file.StandardCopyOption;\n"
                        + "import java.util.Locale;\n"
                        + "public class TextTransform {\n"
                        + "  public void transform(String in, String out, Locale loc,"
                        + " String inEnc, String outEnc) throws Exception {\n"
                        + "    Files.copy(Path.of(in), Path.of(out),"
                        + " StandardCopyOption.REPLACE_EXISTING);\n"
                        + "  }\n"
                        + "}\n",
                StandardCharsets.UTF_8);

        final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new IllegalStateException("System Java compiler is required for tests");
        }
        final int exitCode = compiler.run(null, null, null, src.toString(), txSrc.toString());
        assertEquals(0, exitCode, "StubDiffTool should compile cleanly");

        final Path classFile = workDir.resolve("StubDiffTool.class");
        final Path txClassFile = txDir.resolve("TextTransform.class");
        final Path jarFile = workDir.resolve("stub-diff-tool.jar");
        final Manifest manifest = new Manifest();
        manifest.getMainAttributes().put(Attributes.Name.MANIFEST_VERSION, "1.0");
        manifest.getMainAttributes().put(Attributes.Name.MAIN_CLASS, "StubDiffTool");
        try (JarOutputStream jos = new JarOutputStream(
                Files.newOutputStream(jarFile), manifest)) {
            jos.putNextEntry(new JarEntry("StubDiffTool.class"));
            jos.write(Files.readAllBytes(classFile));
            jos.closeEntry();
            jos.putNextEntry(new JarEntry("com/github/checkstyle/site/TextTransform.class"));
            jos.write(Files.readAllBytes(txClassFile));
            jos.closeEntry();
        }
        return jarFile;
    }

    private List<String> readStubArgs(final Path workDir, final String project) throws Exception {
        final Path argsFile = workDir.resolve("reports").resolve("diff")
                .resolve(project).resolve("args.txt");
        assertTrue(Files.exists(argsFile), "Expected args.txt for project " + project);
        return Files.readAllLines(argsFile, StandardCharsets.UTF_8);
    }

    private String argValueAfter(final List<String> args, final String flag) {
        final int idx = args.indexOf(flag);
        assertTrue(idx >= 0 && idx + 1 < args.size(),
                "Expected flag " + flag + " with value in args: " + args);
        return args.get(idx + 1);
    }

    private void makeExecutableIfPosix(final Path file) throws Exception {
        if (!System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("windows")) {
            final Set<PosixFilePermission> perms = EnumSet.of(
                    PosixFilePermission.OWNER_READ,
                    PosixFilePermission.OWNER_WRITE,
                    PosixFilePermission.OWNER_EXECUTE,
                    PosixFilePermission.GROUP_READ,
                    PosixFilePermission.GROUP_EXECUTE,
                    PosixFilePermission.OTHERS_READ,
                    PosixFilePermission.OTHERS_EXECUTE);
            Files.setPosixFilePermissions(file, perms);
        }
    }

    private Method getDeclaredMethod(final String methodName,
                                     final Class<?>... parameterTypes)
            throws NoSuchMethodException {
        final Method method = DiffTool.class.getDeclaredMethod(methodName, parameterTypes);
        method.setAccessible(true);
        return method;
    }
}
