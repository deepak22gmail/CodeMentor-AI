import { useState } from "react";
import "./CodePlayground.css";
import api from "../services/api";
import Editor from "@monaco-editor/react";

function CodePlayground() {

  const [language, setLanguage] = useState("java");
  const [code, setCode] = useState("");

  const [activeTab, setActiveTab] = useState("analyze");

  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);

  const handleAction = async () => {

    if (!code.trim()) {
      alert("Please enter code");
      return;
    }

    try {

      setLoading(true);

      let endpoint = "/ai/analyze";

      switch (activeTab) {

        case "security":
          endpoint = "/ai/security-scan";
          break;

        case "explain":
          endpoint = "/ai/explain";
          break;

        case "debug":
          endpoint = "/ai/debug";
          break;

        case "optimize":
          endpoint = "/ai/optimize";
          break;

        default:
          endpoint = "/ai/analyze";
      }

      const response = await api.post(endpoint, {
        submissionId: "123",
        language,
        code
      });

      setResult(response.data);

    } catch (error) {

      console.error("FULL ERROR:", error);

      if (error.response) {
        console.log("Status:", error.response.status);
        console.log("Data:", error.response.data);
      }

      alert(
        error.response?.data?.message ||
        error.message ||
        "Request Failed"
      );

    } finally {

      setLoading(false);
    }
  };

  return (

    <section className="playground">

      <h2>Try AI Analysis</h2>

      {/* Tabs */}

      <div className="tabs">

        <button
          className={activeTab === "analyze" ? "active" : ""}
          onClick={() => setActiveTab("analyze")}
        >
          Analyze
        </button>

        <button
          className={activeTab === "security" ? "active" : ""}
          onClick={() => setActiveTab("security")}
        >
          Security
        </button>

        <button
          className={activeTab === "explain" ? "active" : ""}
          onClick={() => setActiveTab("explain")}
        >
          Explain
        </button>

        <button
          className={activeTab === "debug" ? "active" : ""}
          onClick={() => setActiveTab("debug")}
        >
          Debug
        </button>

        <button
          className={activeTab === "optimize" ? "active" : ""}
          onClick={() => setActiveTab("optimize")}
        >
          Optimize
        </button>

      </div>

      {/* Language */}

      <select
        value={language}
        onChange={(e) => setLanguage(e.target.value)}
      >

        <option value="java">Java</option>
        <option value="python">Python</option>
        <option value="javascript">JavaScript</option>
        <option value="c">C</option>
        <option value="cpp">C++</option>
        <option value="go">Go</option>
        <option value="rust">Rust</option>
        <option value="kotlin">Kotlin</option>
        <option value="php">PHP</option>

        <option value="csharp" disabled>
          C# (Coming Soon)
        </option>

      </select>

      {/* Code */}

      <Editor
  height="500px"
  language={language}
  theme="vs-dark"
  value={code}
  onChange={(value) => setCode(value || "")}
/>

      {/* Button */}

      <button
        className="analyze-btn"
        onClick={handleAction}
      >
        {loading
          ? "Processing..."
          : activeTab.toUpperCase()}
      </button>

      {/* Result */}
      {result && (

  <div className="result-card">

    <h3>Result</h3>
    {result?.compilationError && (
  <div className="result-card">
    <h3>Compilation Error</h3>
    <pre>{result.errorOutput}</pre>
  </div>
)}

    {activeTab === "analyze" && (
      <>
        <p>
          <strong>Time Complexity:</strong>
          {" "}
          {result.timeComplexity}
        </p>

        <p>
          <strong>Space Complexity:</strong>
          {" "}
          {result.spaceComplexity}
        </p>

        <p>
          <strong>Quality Score:</strong>
          {" "}
          {result.qualityScore}/100
        </p>

        <h4>Optimization Suggestions</h4>

        <ul>
          {result.optimizationSuggestions?.map((item, index) => (
            <li key={index}>{item}</li>
          ))}
        </ul>

        <h4>Best Practices</h4>

        <ul>
          {result.bestPractices?.map((item, index) => (
            <li key={index}>{item}</li>
          ))}
        </ul>
      </>
    )}

    {activeTab === "security" && (
      <>
        <p>
          <strong>Severity:</strong>
          {" "}
          {result.securitySeverity}
        </p>

        <h4>Security Issues</h4>

        <ul>
          {result.securityIssues?.map((item, index) => (
            <li key={index}>{item}</li>
          ))}
        </ul>
      </>
    )}

    {activeTab === "explain" && (
      <>
        <h4>Algorithm Summary</h4>
        <p>{result.algorithmSummary}</p>

        <h4>Beginner Explanation</h4>
        <p>{result.beginnerExplanation}</p>

        <h4>Line By Line Explanation</h4>
        <p>{result.lineByLineExplanation}</p>
      </>
    )}

    {activeTab === "debug" && (
      <>
        <h4>Error Explanation</h4>
        <p>{result.errorExplanation}</p>

        <h4>Probable Cause</h4>
        <p>{result.probableCause}</p>

        <h4>Fix Suggestions</h4>

        <ul>
          {result.fixSuggestions?.map((item, index) => (
            <li key={index}>{item}</li>
          ))}
        </ul>
      </>
    )}

    {activeTab === "optimize" && (
      <>
        <p>
          <strong>Original Score:</strong>
          {" "}
          {result.qualityScore}
        </p>

        <p>
          <strong>Optimized Score:</strong>
          {" "}
          {result.optimizedCodeScore}
        </p>

        <h4>Optimized Code</h4>

        <pre>
          {result.optimizedCode}
        </pre>

        <h4>Improvements</h4>

        <ul>
          {result.optimizationSuggestions?.map((item, index) => (
            <li key={index}>{item}</li>
          ))}
        </ul>
      </>
    )}

  </div>

)}
    </section>
  );
}

export default CodePlayground;