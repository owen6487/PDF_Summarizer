import React from 'react';
import axios from 'axios';
import { FileText, Upload, Sparkles, AlertCircle, CheckCircle2 } from 'lucide-react';

function Home() {
    const [loading, setLoading] = React.useState(false);   // fix 1
    const [error, setError] = React.useState(null);
    const [file, setFile] = React.useState(null);
    const [summary, setSummary] = React.useState(null);
     const API_URL = import.meta.env.VITE_API_URL;

    // fix 2, 3
    const handleFileChange = (event) => {
        const selectedFile = event.target.files[0];
        if (selectedFile && selectedFile.type === "application/pdf") {
            setFile(selectedFile);
            setError(null);
        } else {
            setError("Please select a PDF file.");
            setFile(null);
        }
    };

    // fix 4, 5, 6, 7, 8, 9, 10
    const handleSubmit = async () => {
        setLoading(true);
        setSummary(null);
        setError(null);

        try {
            let response;

            
                if (!file) {
                    setError("Please select a PDF file first.");
                    return;
                }
                const formData = new FormData();
                formData.append("file", file);
                response = await axios.post(`${API_URL}/api/summarize`, formData, {
                    headers: { "Content-Type": "multipart/form-data" },
                });

            setSummary(response.data);

        } catch (err) {
            setError("An error occurred while generating the summary.");
        } finally {
            setLoading(false);  // fix 4
        }
    };

    return (
        <div className='min-h-screen bg-gray-950 text-white p-6'>
            <div className='max-w-3xl mx-auto'>
                {/* Header */}  
                <header className='mb-8'>
                <div className='flex'>
                    <Sparkles size={30} className='mr-2 text-yellow-500'/>
                    <h1 className='text-3xl font-bold text-white'>PDF Summarizer</h1>
                </div> 
                <span className='text-gray-400'>Upload a PDF to get a summary.</span>
                </header>
                <div className='flex flex-col items-center'>
                    <Upload size={15} className='mr-2 text-yellow-500'/>
                    <h2 className='mb-4 text-2xl font-semibold'>Upload a PDF</h2>
                </div>        
                    { (
                        <div className='mb-4'>
                            <label className="flex flex-col items-center justify-center
                                         border-2 border-dashed border-gray-700 rounded-lg
                                         p-8 cursor-pointer hover:border-gray-500 transition-colors">
                            <FileText size={32} className="text-gray-500 mb-3" />
                            <span className="text-sm font-medium">
                                {file ? file.name : "Click to select a PDF"}
                            </span>
                            <span className="text-xs text-gray-500 mt-1">
                                {file ? `${(file.size / 1024 / 1024).toFixed(2)} MB` : "PDF files only"}
                            </span>
                            <input
                                type="file"
                                accept="application/pdf"
                                onChange={handleFileChange}
                                className='block w-full text-sm text-gray-400 border border-gray-600 rounded-lg cursor-pointer bg-gray-700 focus:outline-none'
                            />
                            </label>
                        </div>
                        )}
                    {error && (
                        <div className='flex items-center bg-red-100 text-red-700 p-3 rounded mb-4'>
                            <AlertCircle size={20} className='mr-2' />
                            {error}
                        </div>
                    )}
                    <button
                       onClick={handleSubmit}
                       disabled={loading}
                       className={`flex items-center justify-center w-full py-3 rounded-lg text-white ${loading ? 'bg-gray-600 cursor-not-allowed' : 'bg-blue-600 hover:bg-blue-700'}`}
                    >
                        {loading ? (
                            <>
                                <CheckCircle2 size={20} className='animate-spin' />
                                Generating summary...
                            </>
                        ) : (
                            <div className="flex">
                                <Sparkles size={15} className='mr-2 text-red-600'/>
                                Generate Summary
                                </div>
                        )}
                    </button>
            
                {/* Summary Section */}
                {summary &&(
                    <div className='mt-8 p-4 bg-gray-800 rounded-lg'>
                        <div className='flex items-center mb-4'>
                            <CheckCircle2 size={20} className='text-green-500 mr-2' />
                            <h3 className='text-lg font-semibold'>Summary</h3>
                        </div>
                        <p>{summary}</p>
                    </div>
                )}

         </div>    
    </div>

            
);
}

export default Home;   
