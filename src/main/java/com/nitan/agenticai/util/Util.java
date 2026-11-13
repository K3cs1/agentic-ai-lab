package com.nitan.agenticai.util;

import com.nitan.agenticai.state.CampaignState;
import lombok.extern.slf4j.Slf4j;
import org.bsc.langgraph4j.CompiledGraph;
import org.bsc.langgraph4j.GraphRepresentation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

@Slf4j
public class Util {

    private static final Random RANDOM = new Random();

    public static void executeWithLatency(String nodeName) {
        int latencyMillis = RANDOM.nextInt(1000, 3000);

        try {
            Thread.sleep(latencyMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Execution was interrupted", e);
        }
        System.out.println(nodeName + " executed.");
    }

    public static void writeMermaidHtml(CompiledGraph<CampaignState> graph) throws IOException {

        GraphRepresentation representation =
                graph.getGraph(GraphRepresentation.Type.MERMAID);

        String mermaid = representation.getContent();

        String html = """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Campaign Graph</title>
                
                    <script type="module">
                        import mermaid from
                            'https://cdn.jsdelivr.net/npm/mermaid@11/dist/mermaid.esm.min.mjs';
                
                        mermaid.initialize({
                            startOnLoad: true,
                            theme: 'default',
                            flowchart: {
                                curve: 'basis'
                            }
                        });
                    </script>
                
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            margin: 40px;
                            background: #f8fafc;
                        }
                
                        h1 {
                            text-align: center;
                        }
                
                        .diagram {
                            background: white;
                            padding: 30px;
                            border-radius: 12px;
                            box-shadow: 0 2px 10px rgba(0,0,0,0.08);
                            overflow: auto;
                        }
                    </style>
                </head>
                <body>
                    <div class="diagram">
                        <pre class="mermaid">
                %s
                        </pre>
                    </div>
                </body>
                </html>
                """.formatted(mermaid);

        Path output = Path.of("target", "campaign-graph.html");

        Files.createDirectories(output.getParent());

        Files.writeString(output, html, StandardCharsets.UTF_8);

        System.out.println("Graph HTML generated: "
                + output.toAbsolutePath());
    }
}
