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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Test class for CommandsUtil.
 */
class CommandsUtilTest {

    /**
     * Tests getOsSpecificCmd for non-Windows OS.
     */
    @Test
    void testGetOsSpecificCmdNonWindows() {
        final String osName = System.getProperty("os.name").toLowerCase(Locale.ENGLISH);
        if (!osName.contains("windows")) {
            final String cmd = CommandsUtil.getOsSpecificCmd("ls -la");
            assertEquals("ls -la", cmd, "Unexpected command for non-Windows OS");
        }
    }

    /**
     * Tests getOsSpecificCmd for Windows OS.
     */
    @Test
    void testGetOsSpecificCmdWindows() {
        final String osName = System.getProperty("os.name").toLowerCase(Locale.ENGLISH);
        if (osName.contains("windows")) {
            final String cmd = CommandsUtil.getOsSpecificCmd("dir");
            assertEquals("cmd /c dir", cmd, "Unexpected command for Windows OS");
        }
    }

    /**
     * Tests getOsSpecificPath.
     */
    @Test
    void testGetOsSpecificPath() {
        final String path = CommandsUtil.getOsSpecificPath("folder", "subfolder", "file.txt");
        final String expected =
                "folder" + File.separator + "subfolder" + File.separator + "file.txt";
        assertEquals(expected, path, "Unexpected OS-specific path");
    }

    /**
     * Tests that a failing list command includes both command and working directory context
     * in the thrown exception message while preserving the exit code.
     *
     * @param tempDir temporary directory provided by JUnit
     * @throws Exception if creating the test directory fails
     */
    @Test
    void testExecuteCmdListFailureIncludesCommandAndDirectory(@TempDir final Path tempDir)
            throws Exception {
        final Path workDir = tempDir.resolve("work dir with spaces");
        Files.createDirectories(workDir);
        final String javaBin = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        final List<String> failingListCmd =
                List.of(javaBin, "--invalid-difftool-test-option");

        final CommandsUtil.CommandExecutionException listEx = assertThrows(
                CommandsUtil.CommandExecutionException.class,
                () -> CommandsUtil.executeCmd(failingListCmd, workDir.toFile()),
                "Expected CommandExecutionException for failing list command");
        assertTrue(listEx.getMessage().contains("--invalid-difftool-test-option"),
                "Exception message should include the failed command");
        assertTrue(listEx.getMessage().contains(workDir.toAbsolutePath().toString()),
                "Exception message should include the working directory");
        assertTrue(listEx.getMessage().contains("Exit code:"),
                "Exception message should preserve exit code information");
    }

    /**
     * Tests that a failing string command includes both command and working directory context
     * in the thrown exception message while preserving the exact exit code.
     *
     * @param tempDir temporary directory provided by JUnit
     * @throws Exception if creating the test directory fails
     */
    @Test
    void testExecuteCmdStringFailureIncludesCommandAndDirectory(@TempDir final Path tempDir)
            throws Exception {
        final Path workDir = tempDir.resolve("work dir with spaces");
        Files.createDirectories(workDir);
        final boolean isWindows =
                System.getProperty("os.name").toLowerCase(Locale.ENGLISH).contains("windows");
        final String failingStrCmd;
        final String expectedExitText;
        if (isWindows) {
            failingStrCmd = "exit 7";
            expectedExitText = "(Exit code: 7)";
        }
        else {
            failingStrCmd = "false";
            expectedExitText = "(Exit code: 1)";
        }

        final CommandsUtil.CommandExecutionException strEx = assertThrows(
                CommandsUtil.CommandExecutionException.class,
                () -> CommandsUtil.executeCmd(failingStrCmd, workDir.toFile()),
                "Expected CommandExecutionException for failing string command");
        assertTrue(strEx.getMessage().contains(failingStrCmd),
                "Exception message should include the failed string command");
        assertTrue(strEx.getMessage().contains(workDir.toAbsolutePath().toString()),
                "Exception message should include the working directory");
        assertTrue(strEx.getMessage().contains(expectedExitText),
                "Exception message should preserve exact exit code");
    }
}
