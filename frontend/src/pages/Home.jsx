import "./Home.css";
import { useNavigate } from "react-router-dom";

export default function Home() {
    
    const navigate = useNavigate();

  return (
    <div className="home">
      <nav className="navbar">
        <h2>CodeMentor AI</h2>

        <div className="nav-links">
          <a href="#">Analyze</a>
          <a href="#">Security</a>
          <a href="#">Explain</a>
          <a href="#">Debug</a>
          <a href="#">Optimize</a>
        </div>
      </nav>

      <section className="hero">
        <div className="hero-left">
          <h1>
            AI Powered
            <span> Code Review</span>
          </h1>

          <p>
            Analyze, Debug, Optimize and Secure your code using
            advanced AI models.
          </p>

          <button  onClick={() => navigate("/playground")}>Get Started</button>
        </div>

        <div className="hero-right">
          <div className="glow-circle"></div>
        </div>
      </section>

      <section className="features">
        <div className="card">
          <h3>Analyze</h3>
          <p>Time Complexity & Quality Score</p>
        </div>

        <div className="card">
          <h3>Security Scan</h3>
          <p>Find Vulnerabilities</p>
        </div>

        <div className="card">
          <h3>Explain</h3>
          <p>Beginner Friendly Explanations</p>
        </div>

        <div className="card">
          <h3>Debug</h3>
          <p>AI Error Analysis</p>
        </div>

        <div className="card">
          <h3>Optimize</h3>
          <p>Improve Code Quality</p>
        </div>
      </section>

    </div>
  );
}